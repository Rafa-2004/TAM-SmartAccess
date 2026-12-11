import sys, pathlib, subprocess, re, html, zlib
src = pathlib.Path(sys.argv[1]); out = pathlib.Path(sys.argv[2]); lib = pathlib.Path(sys.argv[3])
EDGE = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
out.mkdir(parents=True, exist_ok=True)
TPL = """<!DOCTYPE html><html><head><meta charset="utf-8">
<style>html,body{margin:0;padding:0;background:#fff;overflow:hidden}#d{display:inline-block;padding:6px}</style>
<script src="%LIB%"></script></head><body><div id="d"><pre class="mermaid">%SRC%</pre></div>
<script>
mermaid.initialize({startOnLoad:false, theme:'default', fontFamily:'Arial, Helvetica, sans-serif',
  flowchart:{useMaxWidth:false}, sequence:{useMaxWidth:false}, state:{useMaxWidth:false}, er:{useMaxWidth:false}});
mermaid.run().then(()=>{const r=document.getElementById('d').getBoundingClientRect();
 const w=Math.ceil(r.width)+8, h=Math.ceil(r.height)+8;
 const s=document.createElement('style'); s.textContent='@page{size:'+w+'px '+h+'px;margin:0}'; document.head.appendChild(s);
 document.title=w+'x'+h;});
</script></body></html>"""
for f in sorted(src.glob('*.mmd')):
    body = TPL.replace('%LIB%', lib.resolve().as_uri()).replace('%SRC%', html.escape(f.read_text(encoding='utf-8')))
    h = out / (f.stem + '.html'); h.write_text(body, encoding='utf-8')
    pdf = out / (f.stem + '.pdf')
    subprocess.run([EDGE,'--headless=new','--disable-gpu','--no-pdf-header-footer','--allow-file-access-from-files',
        '--virtual-time-budget=15000', f'--print-to-pdf={pdf}', h.resolve().as_uri()], capture_output=True, timeout=120)
    # page size from MediaBox (pt) -> CSS px
    data = pdf.read_bytes()
    m = re.search(rb'/MediaBox\s*\[\s*0\s+0\s+([\d.]+)\s+([\d.]+)', data)
    w, hh = (round(float(m.group(1))/0.75), round(float(m.group(2))/0.75)) if m else (1600,1200)
    pages = len(re.findall(rb'/Type\s*/Page[^s]', data))
    png = out / (f.stem + '.png')
    subprocess.run([EDGE,'--headless=new','--disable-gpu','--hide-scrollbars','--allow-file-access-from-files',
        '--force-device-scale-factor=3', f'--window-size={w},{hh}', '--virtual-time-budget=15000',
        f'--screenshot={png}', h.resolve().as_uri()], capture_output=True, timeout=120)
    print(f.stem, f'{w}x{hh}px', 'pages=', pages, 'png=', png.exists())
