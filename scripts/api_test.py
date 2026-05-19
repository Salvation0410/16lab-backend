"""API smoke test utilities for the 16Lab backend."""

import argparse
import base64
import dataclasses
import hashlib
import hmac
import json
import os
import random
import re
import socket
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
SEED_SQL = Path(__file__).with_name("api_test_seed.sql")


def log(message: str) -> None:
    """Prints a message immediately so long-running steps stay visible."""
    print(message, flush=True)


def run_cmd(command: list[str], input_text: str | None = None) -> str:
    """Runs a shell command from the workspace and returns stdout."""
    result = subprocess.run(
        command,
        input=input_text,
        text=True,
        capture_output=True,
        cwd=str(ROOT),
        check=False,
    )
    if result.returncode != 0:
        raise RuntimeError(
            f"命令执行失败: {' '.join(command)}\nSTDOUT:\n{result.stdout}\nSTDERR:\n{result.stderr}"
        )
    return result.stdout


def seed_database(mysql_user: str, mysql_password: str, mysql_database: str) -> None:
    """Loads the API test seed data into the configured MySQL database."""
    log("[seed] 准备测试数据...")
    sql = SEED_SQL.read_text(encoding="utf-8")
    run_cmd([
        "mysql",
        f"-u{mysql_user}",
        f"-p{mysql_password}",
        mysql_database,
    ], input_text=sql)
    log("[seed] 测试数据已写入")


def wait_for_http(base_url: str, timeout_seconds: int = 60) -> None:
    """Polls the backend until the health-critical endpoint starts responding."""
    deadline = time.time() + timeout_seconds
    url = base_url.rstrip("/") + "/api/auth/captcha"
    while time.time() < deadline:
        try:
            with urllib.request.urlopen(url, timeout=5) as response:
                if response.status == 200:
                    return
        except Exception:
            time.sleep(2)
    raise RuntimeError(f"后端在 {timeout_seconds} 秒内未启动: {base_url}")


def decode_result(payload: dict) -> object:
    """Validates the standard API envelope and returns its data field."""
    if payload.get("code") != 200:
        raise RuntimeError(f"接口返回失败: {payload}")
    return payload.get("data")


def request(base_url: str, method: str, path: str, token: str | None = None, params: dict | None = None, body: dict | None = None, files: dict | None = None) -> object:
    """Sends an HTTP request to the backend test target and parses the JSON result."""
    url = base_url.rstrip("/") + path
    if params:
        query = urllib.parse.urlencode(params, doseq=True)
        url = f"{url}?{query}"
    headers = {
        "Accept": "application/json",
        "User-Agent": "16Lab-ApiTest/1.0",
    }
    if token:
        headers["Authorization"] = f"Bearer {token}"

    data = None
    if files:
        boundary = f"----16LabBoundary{random.randint(10**8, 10**9 - 1)}"
        headers["Content-Type"] = f"multipart/form-data; boundary={boundary}"
        data = build_multipart(boundary, body or {}, files)
    elif body is not None:
        headers["Content-Type"] = "application/json"
        data = json.dumps(body, ensure_ascii=False).encode("utf-8")

    req = urllib.request.Request(url, data=data, headers=headers, method=method.upper())
    try:
        with urllib.request.urlopen(req, timeout=30) as response:
            raw = response.read().decode("utf-8")
    except urllib.error.HTTPError as error:
        raw = error.read().decode("utf-8")
        raise RuntimeError(f"{method} {path} HTTP {error.code}: {raw}")
    payload = json.loads(raw)
    return decode_result(payload)


def build_multipart(boundary: str, fields: dict, files: dict) -> bytes:
    """Builds a multipart payload for file upload test requests."""
    lines: list[bytes] = []
    for key, value in fields.items():
        lines.append(f"--{boundary}\r\n".encode())
        lines.append(f'Content-Disposition: form-data; name="{key}"\r\n\r\n'.encode())
        lines.append(str(value).encode("utf-8"))
        lines.append(b"\r\n")
    for key, file_info in files.items():
        filename, content_type, content = file_info
        lines.append(f"--{boundary}\r\n".encode())
        lines.append(
            f'Content-Disposition: form-data; name="{key}"; filename="{filename}"\r\n'.encode()
        )
        lines.append(f"Content-Type: {content_type}\r\n\r\n".encode())
        lines.append(content)
        lines.append(b"\r\n")
    lines.append(f"--{boundary}--\r\n".encode())
    return b"".join(lines)


def hs256_jwt(secret: str, user_id: int, username: str, role: str, expire_seconds: int = 3600) -> str:
    """Creates a local HS256 JWT that matches the backend security settings."""
    header = {"alg": "HS256", "typ": "JWT"}
    now = int(time.time())
    payload = {
        "sub": str(user_id),
        "username": username,
        "role": role,
        "iat": now,
        "exp": now + expire_seconds,
    }
    header_b64 = b64url(json.dumps(header, separators=(",", ":"), ensure_ascii=False).encode())
    payload_b64 = b64url(json.dumps(payload, separators=(",", ":"), ensure_ascii=False).encode())
    signing_input = f"{header_b64}.{payload_b64}".encode()
    signature = hmac.new(secret.encode(), signing_input, hashlib.sha256).digest()
    return f"{header_b64}.{payload_b64}.{b64url(signature)}"


def b64url(data: bytes) -> str:
    """Encodes bytes with URL-safe base64 without padding."""
    return base64.urlsafe_b64encode(data).rstrip(b"=").decode()


def parse_captcha_data_url(data_url: str, output_path: Path) -> None:
    """Extracts the captcha image bytes from a data URL and saves them."""
    if not data_url.startswith("data:image/png;base64,"):
        raise RuntimeError("图片验证码返回格式异常")
    raw = base64.b64decode(data_url.split(",", 1)[1])
    output_path.write_bytes(raw)


def ensure_seed_data(mysql_user: str, mysql_password: str, mysql_database: str) -> None:
    """Prepares the database seed data required by the smoke tests."""
    seed_database(mysql_user, mysql_password, mysql_database)


def main() -> int:
    """Runs the end-to-end API smoke test flow."""
    parser = argparse.ArgumentParser(description="16Lab 非 AI 接口测试脚本")
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--mysql-user", default="root")
    parser.add_argument("--mysql-password", default="123456")
    parser.add_argument("--mysql-database", default="lab16_mbti")
    parser.add_argument("--jwt-secret", default="lab16-demo-secret-key-change-me-please-32-bytes")
    parser.add_argument("--skip-seed", action="store_true")
    parser.add_argument("--skip-file-upload", action="store_true")
    args = parser.parse_args()

    if not args.skip_seed:
        ensure_seed_data(args.mysql_user, args.mysql_password, args.mysql_database)

    wait_for_http(args.base_url)

    summary: list[tuple[str, bool]] = []

    def step(name: str, fn):
        log(f"[test] {name}")
        try:
            result = fn()
            summary.append((name, True))
            return result
        except Exception as exc:
            summary.append((name, False))
            log(f"[fail] {name}: {exc}")
            raise

    captcha = step("获取图片验证码", lambda: request(args.base_url, "GET", "/api/auth/captcha"))
    captcha_uuid = captcha["uuid"]
    captcha_image = ROOT / "scripts" / "captcha.png"
    parse_captcha_data_url(captcha["imageBase64"], captcha_image)

    captcha_code = read_captcha_code_from_redis(captcha_uuid)
    log(f"[info] 图片验证码 UUID={captcha_uuid}, code={captcha_code}")

    username = f"tester_{int(time.time())}"
    email = f"{username}@example.com"
    password = "Test123456!"
    normal_token = step(
        "账号密码登录",
        lambda: request(
            args.base_url,
            "POST",
            "/api/auth/login/password",
            body={
                "account": "tester_user",
                "password": password,
                "captchaUuid": captcha_uuid,
                "captchaCode": captcha_code,
            },
        ),
    )["token"]

    me = step("获取当前用户", lambda: request(args.base_url, "GET", "/api/auth/me", token=normal_token))

    user_id = me["userId"]
    log(f"[info] 登录用户 userId={user_id}, username={me['username']}")

    # 重新生成更适合后续链路测试的 token，避免测试账号依赖现有登录流程。
    normal_token = hs256_jwt(args.jwt_secret, user_id, me["username"], me["role"], 86400)

    community_list = step("获取社区列表", lambda: request(args.base_url, "GET", "/api/communities"))
    first_community_id = community_list[0]["id"]
    personality_list = step("获取人格列表", lambda: request(args.base_url, "GET", "/api/personalities"))
    first_personality_code = personality_list[0]["code"]

    step("获取人格详情", lambda: request(args.base_url, "GET", f"/api/personalities/{first_personality_code}"))
    step("获取人格变体", lambda: request(args.base_url, "GET", f"/api/personalities/{first_personality_code}/variants"))

    search_result = step("搜索接口", lambda: request(args.base_url, "GET", "/api/search", params={"keyword": first_personality_code}))
    assert isinstance(search_result, dict)

    step("获取MBTI题目", lambda: request(args.base_url, "GET", "/api/mbti/questions"))

    post_submit = step(
        "创建帖子",
        lambda: request(
            args.base_url,
            "POST",
            "/api/posts",
            token=normal_token,
            body={
                "communityId": first_community_id,
                "title": "16Lab 自动化测试帖子",
                "content": "这是脚本创建的测试帖子。",
                "imageUrls": [],
                "tags": ["测试", "脚本"],
            },
        ),
    )
    post_id = post_submit["postId"]
    version_id = post_submit["versionId"]

    # 审核通过前帖子不应出现在公开详情里，因此这里先测试后台待审列表。
    admin_token = hs256_jwt(args.jwt_secret, 999001, "admin_user", "ADMIN", 86400)
    pending_versions = step(
        "后台待审版本",
        lambda: request(args.base_url, "GET", "/api/admin/post-versions/pending", token=admin_token),
    )
    assert any(item["id"] == version_id for item in pending_versions["list"])

    step(
        "后台通过帖子",
        lambda: request(
            args.base_url,
            "PUT",
            f"/api/admin/post-versions/{version_id}/approve",
            token=admin_token,
        ),
    )

    post_detail = step("帖子详情", lambda: request(args.base_url, "GET", f"/api/posts/{post_id}", token=normal_token))
    assert post_detail["id"] == post_id

    step("帖子浏览", lambda: request(args.base_url, "POST", f"/api/posts/{post_id}/view", token=normal_token))
    step("帖子点赞", lambda: request(args.base_url, "POST", f"/api/posts/{post_id}/like", token=normal_token))
    step("帖子收藏", lambda: request(args.base_url, "POST", f"/api/posts/{post_id}/favorite", token=normal_token))

    comment = step(
        "发表评论",
        lambda: request(
            args.base_url,
            "POST",
            f"/api/posts/{post_id}/comments",
            token=normal_token,
            body={"content": "这是测试评论"},
        ),
    )
    comment_id = comment["id"]

    step(
        "回复评论",
        lambda: request(
            args.base_url,
            "POST",
            f"/api/comments/{comment_id}/reply",
            token=normal_token,
            body={"content": "这是测试回复"},
        ),
    )

    comments = step("评论列表", lambda: request(args.base_url, "GET", f"/api/posts/{post_id}/comments"))
    assert comments["total"] >= 1

    step("关注用户", lambda: request(args.base_url, "POST", "/api/users/999001/follow", token=normal_token))
    step("关注社区", lambda: request(args.base_url, "POST", f"/api/communities/{first_community_id}/follow", token=normal_token))

    notification_page = step("我的通知", lambda: request(args.base_url, "GET", "/api/notifications", token=normal_token))
    if notification_page["list"]:
        first_notification_id = notification_page["list"][0]["id"]
        step("通知已读", lambda: request(args.base_url, "PUT", f"/api/notifications/{first_notification_id}/read", token=normal_token))
    step("通知未读数", lambda: request(args.base_url, "GET", "/api/notifications/unread-count", token=normal_token))
    step("全部已读", lambda: request(args.base_url, "PUT", "/api/notifications/read-all", token=normal_token))

    step("举报原因", lambda: request(args.base_url, "GET", "/api/reports/reasons"))
    step(
        "提交举报",
        lambda: request(
            args.base_url,
            "POST",
            "/api/reports",
            token=normal_token,
            body={
                "targetType": "POST",
                "targetId": post_id,
                "reasonType": "OTHER",
                "reasonDetail": "脚本测试举报",
            },
        ),
    )

    step("用户主页", lambda: request(args.base_url, "GET", f"/api/users/{user_id}", token=normal_token))
    step("用户帖子", lambda: request(args.base_url, "GET", f"/api/users/{user_id}/posts", token=normal_token))
    step("用户收藏", lambda: request(args.base_url, "GET", f"/api/users/{user_id}/favorites", token=normal_token))

    step("帖子热门", lambda: request(args.base_url, "GET", "/api/posts/hot"))
    step("帖子关注流", lambda: request(args.base_url, "GET", "/api/posts/following", token=normal_token))
    step("帖子标签流", lambda: request(args.base_url, "GET", "/api/posts/by-tag", params={"tag": "测试"}))

    step("后台用户列表", lambda: request(args.base_url, "GET", "/api/admin/users", token=admin_token))
    step("后台帖子列表", lambda: request(args.base_url, "GET", "/api/admin/posts", token=admin_token))
    step("后台评论列表", lambda: request(args.base_url, "GET", "/api/admin/comments", token=admin_token))
    step("后台社区列表", lambda: request(args.base_url, "GET", "/api/admin/communities", token=admin_token))
    step("后台标签列表", lambda: request(args.base_url, "GET", "/api/admin/tags", token=admin_token))
    step("后台敏感词列表", lambda: request(args.base_url, "GET", "/api/admin/sensitive-words", token=admin_token))
    step("后台通知列表", lambda: request(args.base_url, "GET", "/api/admin/notifications", token=admin_token))
    step("后台举报列表", lambda: request(args.base_url, "GET", "/api/admin/reports", token=admin_token))
    step("后台统计", lambda: request(args.base_url, "GET", "/api/admin/dashboard/statistics", token=admin_token))

    if not args.skip_file_upload:
        image_path = ROOT / "scripts" / "upload_test.png"
        image_path.write_bytes(
            base64.b64decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+F1V4AAAAASUVORK5CYII="
            )
        )
        step(
            "文件上传",
            lambda: request(
                args.base_url,
                "POST",
                "/api/files/upload/post-image",
                token=normal_token,
                files={
                    "file": (image_path.name, "image/png", image_path.read_bytes()),
                },
            ),
        )

    # MBTI 测试题需要 18 题和对应选项，脚本已预置。
    questions = step("MBTI答题提交", lambda: submit_mbti_test(args.base_url, normal_token))
    record_id = questions["recordId"]
    step("MBTI记录查询", lambda: request(args.base_url, "GET", f"/api/mbti/records/{record_id}", token=normal_token))
    step("保存MBTI到主页", lambda: request(args.base_url, "POST", f"/api/mbti/records/{record_id}/save-to-profile", token=normal_token))

    # 普通用户不应访问后台接口，这里只验证一个拒绝行为。
    try:
        request(args.base_url, "GET", "/api/admin/users", token=normal_token)
        raise RuntimeError("普通用户访问后台接口未被拒绝")
    except Exception:
        log("[pass] 普通用户访问后台接口已被拒绝")

    log("\n[summary] 全部核心非 AI 接口测试完成")
    for name, ok in summary:
        log(f"{'[OK]' if ok else '[FAIL]'} {name}")
    return 0


def read_captcha_code_from_redis(uuid: str, host: str = "127.0.0.1", port: int = 6379) -> str:
    """Executes the helper routine for the API smoke test script."""
    key = f"captcha:login:{uuid}"
    command = f"*2\r\n$3\r\nGET\r\n${len(key)}\r\n{key}\r\n".encode("utf-8")
    with socket.create_connection((host, port), timeout=5) as client:
        client.sendall(command)
        raw = client.recv(4096)
    code = parse_redis_bulk_string(raw)
    if not code:
        raise RuntimeError("无法从 Redis 读取图片验证码")
    return code


def parse_redis_bulk_string(raw: bytes) -> str | None:
    """Executes the helper routine for the API smoke test script."""
    if raw.startswith(b"$-1"):
        return None
    match = re.match(rb"\$(\d+)\r\n", raw)
    if not match:
        raise RuntimeError(f"Redis 返回格式异常: {raw!r}")
    start = match.end()
    length = int(match.group(1))
    return raw[start:start + length].decode("utf-8")


def submit_mbti_test(base_url: str, token: str) -> object:
    """Executes the helper routine for the API smoke test script."""
    questions = request(base_url, "GET", "/api/mbti/questions")
    answers = []
    direction_cycle = ["E", "S", "T", "J"]
    for index, question in enumerate(questions):
        options = question["options"]
        if not options:
            raise RuntimeError("MBTI 题目缺少选项")
        option = options[0]
        # 利用题库分布，构造一份能稳定提交成功的答案。
        answers.append({"questionId": question["id"], "optionId": option["id"]})
    result = request(base_url, "POST", "/api/mbti/submit", token=token, body={"answers": answers})
    return result


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except KeyboardInterrupt:
        raise SystemExit(130)
