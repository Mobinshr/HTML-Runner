#!/usr/bin/env python3
"""Validate Android Gradle release metadata without coupling it to README copy."""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument(
        "--gradle-file",
        required=True,
        help="Gradle file containing android.defaultConfig versionName/versionCode",
    )
    # Kept for compatibility with existing invocations; README is not a
    # source of release metadata.
    parser.add_argument("--readme", default="README.md", help=argparse.SUPPRESS)
    parser.add_argument("--apk-prefix", help="Validate the canonical release APK prefix")
    args = parser.parse_args()

    gradle_path = Path(args.gradle_file)
    if not gradle_path.is_file():
        print(f"::error::Missing Gradle metadata file: {gradle_path}")
        return 1

    gradle_text = gradle_path.read_text(encoding="utf-8")
    name_match = re.search(r"""\bversionName\s*(?:=)?\s*["']([^"']+)["']""", gradle_text)
    code_match = re.search(r"""\bversionCode\s*(?:=)?\s*(\d+)""", gradle_text)
    if not name_match or not code_match:
        print(f"::error::Could not read versionName/versionCode from {gradle_path}")
        return 1

    version_name = name_match.group(1)
    version_code = int(code_match.group(1))
    if version_code < 1:
        print("::error::versionCode must be a positive integer")
        return 1

    if args.apk_prefix and not re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", args.apk_prefix):
        print("::error::--apk-prefix must be a lowercase hyphenated slug")
        return 1

    print(f"Gradle application metadata verified: {version_name} (versionCode {version_code}).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
