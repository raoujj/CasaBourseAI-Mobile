# Nettoie les commentaires d'en-tete en doublon dans CasaBourseAI.
# Garde le premier commentaire Fichier/Responsable, supprime les
# suivants avant le package Java ou la balise racine XML.
# Usage, depuis la racine du projet :
#   python nettoyer-commentaires-doublons.py
import re
from pathlib import Path

ROOT = Path("app/src/main")
changed = []

for path in list(ROOT.rglob("*.java")) + list(ROOT.rglob("*.xml")):
    text = path.read_text(encoding="utf-8", errors="ignore")
    original = text

    if path.suffix == ".java":
        # Tous les blocs /* ... */ avant package
        head, sep, rest = text.partition("package ")
        if not sep:
            continue
        blocks = list(re.finditer(r"/\*.*?\*/\s*", head, re.S))
        header_blocks = [b for b in blocks if "Responsable" in b.group(0) or "Fichier" in b.group(0)]
        if len(header_blocks) > 1:
            for b in reversed(header_blocks[1:]):
                head = head[:b.start()] + head[b.end():]
            text = head + sep + rest
    else:
        # Tous les blocs <!-- ... --> avant la balise racine
        m = re.search(r"<(?!\?|!--)[A-Za-z]", text)
        if not m:
            continue
        head, rest = text[:m.start()], text[m.start():]
        blocks = list(re.finditer(r"<!--.*?-->\s*", head, re.S))
        header_blocks = [b for b in blocks if "Responsable" in b.group(0) or "Fichier" in b.group(0)]
        if len(header_blocks) > 1:
            for b in reversed(header_blocks[1:]):
                head = head[:b.start()] + head[b.end():]
            text = head + rest

    if text != original:
        path.write_text(text, encoding="utf-8")
        changed.append(str(path))

print(f"Fichiers nettoyes : {len(changed)}")
for c in changed:
    print(" -", c)
