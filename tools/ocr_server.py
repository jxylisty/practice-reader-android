#!/usr/bin/env python3
"""Minimal local LAN OCR endpoint compatible with PracticeReader Android.

Install:
    pip install rapidocr-onnxruntime pillow numpy

Run on the PC hosting your gateway:
    python tools/ocr_server.py --host 0.0.0.0 --port 7865

Then set "独立 OCR 接口" in the app to:
    http://<PC-LAN-IP>:7865/ocr
"""

import argparse
import base64
import io
import json
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

MAX_BODY = 16 * 1024 * 1024
ENGINE = None


def load_engine():
    global ENGINE
    if ENGINE is None:
        from rapidocr_onnxruntime import RapidOCR
        ENGINE = RapidOCR()
    return ENGINE


def ocr_bytes(img_bytes: bytes) -> str:
    import numpy as np
    from PIL import Image

    img = Image.open(io.BytesIO(img_bytes)).convert("RGB")
    result, _ = load_engine()(np.array(img))
    if not result:
        return ""
    # Sort recognized boxes top-to-bottom, left-to-right
    lines = []
    for box, text, _score in sorted(result, key=lambda r: (min(p[1] for p in r[0]), min(p[0] for p in r[0]))):
        t = (text or "").strip()
        if t:
            lines.append(t)
    return "\n".join(lines)


class Handler(BaseHTTPRequestHandler):
    def _send_json(self, code: int, obj: dict):
        body = json.dumps(obj, ensure_ascii=False).encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if self.path.rstrip("/") == "/health":
            self._send_json(200, {"ok": True})
            return
        self._send_json(404, {"error": "not_found"})

    def do_POST(self):
        if self.path.rstrip("/") != "/ocr":
            self._send_json(404, {"error": "use POST /ocr"})
            return
        length = int(self.headers.get("Content-Length") or "0")
        if length <= 0 or length > MAX_BODY:
            self._send_json(400, {"error": "invalid_content_length"})
            return
        try:
            payload = json.loads(self.rfile.read(length).decode("utf-8"))
            images = payload.get("images") or []
            if not isinstance(images, list) or not images or len(images) > 16:
                self._send_json(400, {"error": "images must be a list of 1..16 base64 JPEGs"})
                return
            t0 = time.time()
            pages = []
            for item in images:
                if isinstance(item, str) and "," in item and item.startswith("data:"):
                    item = item.split(",", 1)[1]
                pages.append(ocr_bytes(base64.b64decode(item)))
            elapsed_ms = int((time.time() - t0) * 1000)
            self._send_json(200, {
                "pages": pages,
                "text": "\n\n".join(p for p in pages if p),
                "elapsed_ms": elapsed_ms,
            })
        except Exception as exc:
            self._send_json(500, {"error": str(exc)})

    def log_message(self, fmt, *args):
        print(f"[ocr] {self.address_string()} {fmt % args}", flush=True)


def main():
    parser = argparse.ArgumentParser(description="Local RapidOCR HTTP server for PracticeReader")
    parser.add_argument("--host", default="0.0.0.0")
    parser.add_argument("--port", type=int, default=7865)
    args = parser.parse_args()
    print(f"Preloading RapidOCR model...", flush=True)
    load_engine()
    print(f"Listening on http://{args.host}:{args.port}/ocr (health: /health)", flush=True)
    ThreadingHTTPServer((args.host, args.port), Handler).serve_forever()


if __name__ == "__main__":
    main()
