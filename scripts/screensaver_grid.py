"""Refresh the README from the install catalog and the bundled preview index."""

from html import escape
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def screensaver_grid(prefix=''):
    catalog = json.loads((ROOT / 'app/screensavers.json').read_text())
    previews = json.loads((ROOT / 'app/previews/index.json').read_text())
    rows = ['<table>']
    for i, saver in enumerate(sorted(catalog, key=lambda item: item['name'].lower())):
        package, component = saver['dream'].split('/')
        if component.startswith('.'):
            component = package + component
        image = 'app/previews/' + previews[package + '/' + component]
        if not (ROOT / image).is_file():
            raise FileNotFoundError(image)
        name = escape(saver['name'])
        repo = escape(saver['repo'])
        if i % 3 == 0:
            rows.append('  <tr>')
        rows.append(f'    <td align="center" width="33%"><a href="https://github.com/{repo}">'
                    f'<img src="{prefix}{image}" alt="{name} preview"><br>{name}</a></td>')
        if i % 3 == 2 or i == len(catalog) - 1:
            rows.append('  </tr>')
    return '\n'.join([*rows, '</table>', '',
            'Fireworks Bay previews adapt [film by yamayamaworld](https://github.com/jeremykenedy/fireworks-bay/blob/v1.0.0/NOTICE) under [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).',
            'Jellyfish Tides previews use [footage by FASTILY](https://github.com/jeremykenedy/jellyfish-tides/blob/v1.0.0/NOTICE), adapted under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).'])


def gallery_page():
    return '# Screensaver repositories\n\nSelect a screenshot or name to open the repository on GitHub.\n\n' + screensaver_grid('../') + '\n'


if __name__ == '__main__':
    readme = ROOT / 'README.md'
    before, rest = readme.read_text().split('<!-- screensavers:start -->\n')
    _, after = rest.split('\n<!-- screensavers:end -->')
    readme.write_text(before + '<!-- screensavers:start -->\n' + screensaver_grid()
                      + '\n<!-- screensavers:end -->' + after)
    (ROOT / 'docs/screensaver-gallery.md').write_text(gallery_page())
