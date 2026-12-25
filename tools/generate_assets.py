#!/usr/bin/env python3
"""Gera os recursos originais do mod a partir das definições em tools/. Rode: python3 tools/generate_assets.py"""
import json
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import lang  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources'
ASSETS = RES / 'assets/cosmoawakening'


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def merge_lang():
    for index, code in enumerate(('pt_br', 'en_us')):
        path = ASSETS / 'lang' / (code + '.json')
        current = json.loads(path.read_text(encoding='utf-8'))
        for key, value in lang.ENTRIES.items():
            current[key] = value[index]
        write_json(path, current)


if __name__ == '__main__':
    merge_lang()
    print('idiomas: %d chaves geradas' % len(lang.ENTRIES))
