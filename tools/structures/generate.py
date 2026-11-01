import filecmp
import json
import os
import shutil
import sys
import tempfile

import data
import decor
import world


def generated_files(root):
    for folder, _, names in os.walk(root):
        for name in names:
            yield os.path.relpath(os.path.join(folder, name), root)


def differences(generated, shipped):
    found = []
    for rel in sorted(generated_files(generated)):
        theirs = os.path.join(shipped, rel)
        if not os.path.exists(theirs):
            found.append(f'not shipped: {rel}')
        elif not filecmp.cmp(os.path.join(generated, rel), theirs, shallow=False):
            found.append(f'differs: {rel}')
    templates = os.path.join(shipped, 'structure', 'vault')
    for rel in sorted(generated_files(templates)):
        full = os.path.join('structure', 'vault', rel)
        if not os.path.exists(os.path.join(generated, full)):
            found.append(f'not generated: {full}')
    return found


def check_lore_keys():
    path = os.path.join(world.REPO, 'src', 'main', 'resources', 'assets', 'more-doors', 'lang', 'en_us.json')
    with open(path, encoding='utf8') as f:
        missing = decor.missing_lore_keys(json.load(f))
    if missing:
        sys.exit('lore keys missing from en_us.json: ' + ', '.join(missing))


def main():
    shipped = world.ROOT
    if '--check' not in sys.argv[1:]:
        data.write_all()
        check_lore_keys()
        return
    target = tempfile.mkdtemp()
    try:
        world.ROOT = target
        data.write_all()
        found = differences(target, shipped)
        check_lore_keys()
    finally:
        shutil.rmtree(target)
    for line in found:
        print(line)
    if found:
        sys.exit(1)
    print('Generated files match what ships.')


if __name__ == '__main__':
    main()
