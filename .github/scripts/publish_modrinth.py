#!/usr/bin/env python3
import glob
import json
import os
import re
import sys
import urllib.error
import urllib.request
import uuid

API = "https://api.modrinth.com/v2"
USER_AGENT = "AnarchByte0/LazyLoader/release-publisher (https://github.com/AnarchByte0/LazyLoader)"

GAME_VERSIONS_MAP = {
    "1.20.1": ["1.20", "1.20.1"],
    "1.20.4": ["1.20.3", "1.20.4"],
    "1.20.6": ["1.20.5", "1.20.6"],
    "1.21.1": ["1.21", "1.21.1"],
    "1.21.4": ["1.21.4", "1.21.5"],
    "1.21.8": ["1.21.6", "1.21.7", "1.21.8"],
    "1.21.11": ["1.21.11"],
    "26.1.2": ["26.1", "26.1.1", "26.1.2"],
    "26.2": ["26.2"],
    "26.3": ["26.3"],
    "26.4.1": ["26.4", "26.4.1"],
}

JAR_RE = re.compile(r"^lazyloader-(\d+\.\d+(?:\.\d+)?)\+mc(.+?)-(fabric|neoforge)\.jar$")


def api_json(method, path, token, payload=None):
    data = None
    headers = {
        "User-Agent": USER_AGENT,
        "Authorization": token,
    }
    if payload is not None:
        data = json.dumps(payload).encode("utf-8")
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(API + path, data=data, headers=headers, method=method)
    with urllib.request.urlopen(req, timeout=60) as resp:
        raw = resp.read().decode("utf-8")
        return json.loads(raw) if raw else None


def upload_version(token, meta, jar_path):
    boundary = "----LazyLoaderModrinth" + uuid.uuid4().hex
    parts = []

    def add_field(name, value):
        parts.append(f"--{boundary}\r\n".encode("utf-8"))
        parts.append(f'Content-Disposition: form-data; name="{name}"\r\n\r\n'.encode("utf-8"))
        parts.append(value.encode("utf-8"))
        parts.append(b"\r\n")

    add_field("data", json.dumps(meta))

    filename = os.path.basename(jar_path)
    with open(jar_path, "rb") as f:
        file_bytes = f.read()

    parts.append(f"--{boundary}\r\n".encode("utf-8"))
    parts.append(f'Content-Disposition: form-data; name="file"; filename="{filename}"\r\n'.encode("utf-8"))
    parts.append(b"Content-Type: application/java-archive\r\n\r\n")
    parts.append(file_bytes)
    parts.append(b"\r\n")
    parts.append(f"--{boundary}--\r\n".encode("utf-8"))

    body = b"".join(parts)
    headers = {
        "User-Agent": USER_AGENT,
        "Authorization": token,
        "Content-Type": f"multipart/form-data; boundary={boundary}",
        "Content-Length": str(len(body)),
    }
    req = urllib.request.Request(API + "/version", data=body, headers=headers, method="POST")
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.loads(resp.read().decode("utf-8"))


def main():
    token = os.environ.get("MODRINTH_TOKEN", "").strip()
    project_id = os.environ.get("MODRINTH_PROJECT_ID", "").strip()
    if not token or not project_id:
        print("MODRINTH_TOKEN or MODRINTH_PROJECT_ID is not set; skipping Modrinth publish.")
        return 0

    dist_dir = os.environ.get("DIST_DIR", "dist").strip()
    readme_path = os.environ.get("README_PATH", "README.md").strip()
    release_tag = os.environ.get("RELEASE_TAG", "").strip()
    changelog_override = os.environ.get("RELEASE_CHANGELOG", "").strip()

    if readme_path and os.path.isfile(readme_path):
        with open(readme_path, "r", encoding="utf-8") as f:
            readme = f.read()
        readme = readme.replace(
            'src="common/src/main/resources/assets/lazyloader/icon.png"',
            'src="https://raw.githubusercontent.com/AnarchByte0/LazyLoader/main/common/src/main/resources/assets/lazyloader/icon.png"',
        )
        for rel in (
            "README.uk.md",
            "README.de.md",
            "README.es.md",
            "README.fr.md",
            "README.pl.md",
            "README.zh.md",
            "versions/README.md",
            "LICENSE",
        ):
            readme = readme.replace(f"({rel})", f"(https://github.com/AnarchByte0/LazyLoader/blob/main/{rel})")
        print(f"Syncing Modrinth project body from {readme_path} ({len(readme)} chars)...")
        api_json(
            "PATCH",
            f"/project/{project_id}",
            token,
            {
                "title": "Lazy Loader",
                "body": readme,
                "description": "Instant language switching, pinned languages, quick toggle hotkey, drag-and-drop packs & servers, smart pack reload, skip warnings & presets.",
                "donation_urls": [
                    {"id": "ko-fi", "platform": "Ko-fi", "url": "https://ko-fi.com/anarchbyte"},
                    {"id": "bmac", "platform": "Buy Me a Coffee", "url": "https://buymeacoffee.com/anarchbyte"},
                ],
            },
        )

    existing = api_json("GET", f"/project/{project_id}/version", token) or []
    existing_numbers = {v.get("version_number") for v in existing}
    print(f"Found {len(existing_numbers)} existing version(s) on Modrinth.")

    jars = sorted(glob.glob(os.path.join(dist_dir, "lazyloader-*.jar")))
    jars = [j for j in jars if not j.endswith("-sources.jar")]
    if not jars:
        print(f"ERROR: No runnable lazyloader-*.jar found in {dist_dir}", file=sys.stderr)
        return 1

    uploaded = 0
    skipped = 0
    for jar_path in jars:
        filename = os.path.basename(jar_path)
        m = JAR_RE.match(filename)
        if not m:
            print(f"Skipping unrecognized file: {filename}")
            continue
        mod_ver, mc_ver, loader = m.group(1), m.group(2), m.group(3)
        is_neoforge = loader == "neoforge"
        version_number = f"{mod_ver}+mc{mc_ver}-{loader}"
        if version_number in existing_numbers:
            print(f"SKIP (already published): {version_number}")
            skipped += 1
            continue

        loader_label = "NeoForge" if is_neoforge else "Fabric"
        game_versions = GAME_VERSIONS_MAP.get(mc_ver, [mc_ver])
        if changelog_override:
            changelog = changelog_override
        elif release_tag:
            changelog = f"Release {release_tag} ({loader_label}) for Minecraft {mc_ver}.\n\nSee GitHub Release for details: https://github.com/AnarchByte0/LazyLoader/releases/tag/{release_tag}"
        else:
            changelog = f"Lazy Loader {mod_ver} ({loader_label}) for Minecraft {mc_ver}."

        deps = (
            []
            if is_neoforge
            else [
                {"project_id": "P7dR8mSH", "dependency_type": "required"},
                {"project_id": "mOgUt4GM", "dependency_type": "optional"},
            ]
        )
        display_name = f"Lazy Loader {mod_ver} [{loader_label}] (MC {mc_ver})"

        meta = {
            "project_id": project_id,
            "name": display_name,
            "version_number": version_number,
            "changelog": changelog,
            "dependencies": deps,
            "game_versions": game_versions,
            "version_type": os.environ.get("MODRINTH_VERSION_TYPE", "beta").strip() or "beta",
            "loaders": [loader],
            "featured": True,
            "file_parts": ["file"],
            "primary_file": "file",
        }
        try:
            res = upload_version(token, meta, jar_path)
            vid = res.get("id")
            if vid:
                try:
                    env_req = urllib.request.Request(
                        f"https://api.modrinth.com/v3/version/{vid}",
                        data=json.dumps({"environment": "client_only"}).encode("utf-8"),
                        headers={
                            "User-Agent": USER_AGENT,
                            "Authorization": token,
                            "Content-Type": "application/json",
                        },
                        method="PATCH",
                    )
                    with urllib.request.urlopen(env_req, timeout=30):
                        pass
                except Exception as env_err:
                    print(f"WARN: failed setting client_only on {vid}: {env_err}")
            print(f"OK: {version_number} -> {vid} ({','.join(game_versions)}, client_only)")
            uploaded += 1
        except urllib.error.HTTPError as e:
            err_body = e.read().decode("utf-8", errors="replace")
            print(f"ERROR uploading {version_number}: HTTP {e.code} {err_body}", file=sys.stderr)
            return 1

    print(f"Done. Uploaded: {uploaded}, Skipped: {skipped}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
