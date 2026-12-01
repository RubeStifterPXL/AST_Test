#!/usr/bin/env python3
"""Haalt geheimen uit rapporten vóór ze als artifact gepubliceerd worden.

GitHub maskeert secrets in de logs, maar niet in artifacts. Newman (json, htmlextra), Allure-bijlagen
(request headers) en andere rapporten kunnen het wachtwoord van de testgebruikers en Bearer-tokens
bevatten. Dit script vervangt in alle tekstbestanden onder de opgegeven mappen:

- het wachtwoord uit QA_PASSWORD (ook URL-, HTML- en JSON-gecodeerd),
- elke JWT (access/refresh/id-token van Keycloak),

door [REDACTED], en controleert daarna dat er niets meer overblijft (exit 1 als dat wel zo is).

Gebruik: python3 .github/scripts/redact_secrets.py <map> [<map> ...]
"""
import html
import json
import os
import re
import sys
import urllib.parse
import zipfile

MASK = "[REDACTED]"
JWT = re.compile(r"eyJ[A-Za-z0-9_-]{8,}\.eyJ[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]*")
MAX_BYTES = 200 * 1024 * 1024


def password_variants():
    pw = os.environ.get("QA_PASSWORD", "")
    if not pw:
        return []
    variants = {pw, urllib.parse.quote(pw, safe=""), urllib.parse.quote_plus(pw), html.escape(pw),
                json.dumps(pw)[1:-1], html.escape(json.dumps(pw)[1:-1])}
    # Langste eerst, zodat een gecodeerde variant niet half vervangen wordt
    return sorted((v for v in variants if v), key=len, reverse=True)


def redact_text(text, variants):
    count = 0
    for v in variants:
        if v in text:
            count += text.count(v)
            text = text.replace(v, MASK)
    text, n = JWT.subn(MASK, text)
    return text, count + n


def leaks(text, variants):
    return any(v in text for v in variants) or bool(JWT.search(text))


def iter_files(paths):
    """Alle bestanden onder de opgegeven mappen (of de bestanden zelf); wat niet bestaat wordt overgeslagen."""
    for p in paths:
        if os.path.isfile(p):
            yield p
        elif os.path.isdir(p):
            for root, _, names in os.walk(p):
                for name in names:
                    yield os.path.join(root, name)


def main(dirs):
    variants = password_variants()
    if not variants:
        print("::warning::QA_PASSWORD is leeg: enkel tokens worden gemaskeerd.")
    files = changed = total = 0
    remaining = []
    for path in iter_files(dirs):
        name = os.path.basename(path)
        if os.path.getsize(path) > MAX_BYTES:
            continue
        if zipfile.is_zipfile(path) and not name.endswith((".png", ".jpg")):
            # Zip-archieven (bv. Playwright-traces) kunnen we niet veilig herschrijven: verwijderen
            os.remove(path)
            print(f"verwijderd (archief, niet te controleren): {path}")
            continue
        with open(path, "rb") as f:
            raw = f.read()
        try:
            text = raw.decode("utf-8")
        except UnicodeDecodeError:
            continue  # binair (screenshot, pdf)
        files += 1
        new, n = redact_text(text, variants)
        if n:
            changed += 1
            total += n
            with open(path, "w", encoding="utf-8") as f:
                f.write(new)
        if leaks(new, variants):
            remaining.append(path)
    print(f"redact-secrets: {files} tekstbestanden nagekeken, {total} geheimen gemaskeerd in {changed} bestanden.")
    if remaining:
        for path in remaining:
            print(f"::error::Geheim blijft zichtbaar in {path}")
        return 1
    return 0


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(2)
    sys.exit(main(sys.argv[1:]))
