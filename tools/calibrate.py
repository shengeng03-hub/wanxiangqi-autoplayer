#!/usr/bin/env python3
"""把截图像素坐标换算成 layout JSON 使用的比例坐标。

用法:
    python3 tools/calibrate.py --width 2400 --height 1080 \
        --points refresh:2050,820 level_up:2050,650
"""
import argparse
import json


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--width", type=int, required=True, help="截图宽度(像素)")
    parser.add_argument("--height", type=int, required=True, help="截图高度(像素)")
    parser.add_argument("--points", nargs="+", required=True,
                        help="name:x,y 形式的点位，可多个")
    args = parser.parse_args()

    result = {}
    for item in args.points:
        name, _, coords = item.partition(":")
        x_str, _, y_str = coords.partition(",")
        x, y = int(x_str), int(y_str)
        if not (0 <= x <= args.width and 0 <= y <= args.height):
            raise SystemExit(f"点位 {name} ({x},{y}) 超出截图范围")
        result[name] = {
            "x_ratio": round(x / args.width, 4),
            "y_ratio": round(y / args.height, 4),
        }
    print(json.dumps(result, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
