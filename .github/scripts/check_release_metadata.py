#!/usr/bin/env python3
"""Fail CI when Android Gradle version metadata drifts from README.md."""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--gradle-file", required=True, help="Gradle file containing android.defaultConfig versionName/versionCode")
    parser.add_argument("--readme", default="README.md")
    parser.add_argument("--apk-prefix", help="Validate the versioned release tag and APK filename in README.md")
    args = parser.parse_args()

    gradle_path = Path(args.gradle_file)
    readme_path = Path(args.readme)
    if not gradle_path.is_file() or not readme_path.is_file():
        print(f"::error::Missing metadata file: {gradle_path} or {readme_path}")
        return 1

    gradle_text = gradle_path.read_text(encoding="utf-8")
    readme_text = readme_path.read_text(encoding="utf-8")

    name_match = re.search(r"""\bversionName\s*(?:=)?\s*["']([^"']+)["']""", gradle_text)
    code_match = re.search(r"""\bversionCode\s*(?:=)?\s*(\d+)""", gradle_text)
    if not name_match or not code_match:
        print(f"::error::Could not read versionName/versionCode from {gradle_path}")
        return 1

    version_name = name_match.group(1)
    version_code = code_match.group(1)
    if int(version_code) < 1:
        print("::error::versionCode must be a positive integer")
        return 1

    same_line_patterns = (
        re.compile(
            re.escape(version_name)
            + r"[^\r\n]{0,120}?(?:versionCode|version\s*code)\s*[:=]?\s*"
            + re.escape(version_code)
            + r"(?!\d)",
            re.IGNORECASE,
        ),
        re.compile(
            r"(?:versionCode|version\s*code)\s*[:=]?\s*"
            + re.escape(version_code)
            + r"(?!\d)[^\r\n]{0,120}?"
            + re.escape(version_name),
            re.IGNORECASE,
        ),
    )
    if not any(pattern.search(readme_text) for pattern in same_line_patterns):
        print(
            "::error::README release metadata does not match Gradle: "
            f"expected {version_name} (versionCode {version_code}) on one line."
        )
        return 1

    if args.apk_prefix:
        if not re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", args.apk_prefix):
            print("::error::--apk-prefix must be a lowercase hyphenated slug")
            return 1
        expected_tag = f"v{version_name}"
        expected_apk = f"{args.apk_prefix}-v{version_name}.apk"
        tag_match = re.search(r"(?m)^\\*\\*Release tag:\\*\\*\\s*`([^`]+)`\\s*$", readme_text)
        apk_match = re.search(r"(?m)^\\*\\*Release APK:\\*\\*\\s*`([^`]+)`\\s*$", readme_text)
        if not tag_match or tag_match.group(1) != expected_tag:
            print(f"::error::README release tag must be {expected_tag}")
            return 1
        if not apk_match or apk_match.group(1) != expected_apk:
            print(f"::error::README release APK must be {expected_apk}")
            return 1

    print(f"Release metadata verified: {version_name} (versionCode {version_code}).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
