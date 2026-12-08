import fs from 'node:fs'
import path from 'node:path'

const targetDir = process.argv[2]
const attributionSnippet = (process.env.DTSTACK_ATTRIBUTION_HTML || '').trim()
const googleTagId = (process.env.GOOGLE_TAG_ID || '').trim()
const baiduSiteId = (process.env.BAIDU_SITE_ID || '').trim()

if (!targetDir) {
  console.error('Usage: node inject-attribution.mjs <html-directory>')
  process.exit(1)
}

const snippets = []

if (attributionSnippet) {
  snippets.push(attributionSnippet)
}

if (googleTagId) {
  snippets.push(`<!-- Google tag (gtag.js) -->
<script async src="https://www.googletagmanager.com/gtag/js?id=${googleTagId}"></script>
<script>
  window.dataLayer = window.dataLayer || [];
  function gtag(){dataLayer.push(arguments);}
  gtag('js', new Date());

  gtag('config', '${googleTagId}');
</script>`)
}

if (baiduSiteId) {
  snippets.push(`<script>
var _hmt = _hmt || [];
(function() {
  var hm = document.createElement("script");
  hm.src = "https://hm.baidu.com/hm.js?${baiduSiteId}";
  var s = document.getElementsByTagName("script")[0];
  s.parentNode.insertBefore(hm, s);
})();
</script>`)
}

if (snippets.length === 0) {
  console.log('No analytics configuration found; skip HTML injection.')
  process.exit(0)
}

const snippet = snippets.join('\n')

if (!fs.existsSync(targetDir) || !fs.statSync(targetDir).isDirectory()) {
  console.error('HTML directory does not exist: ' + targetDir)
  process.exit(1)
}

const startMarker = '<!-- dtstack-attribution:start -->'
const endMarker = '<!-- dtstack-attribution:end -->'
const managedBlock = /\s*<!-- dtstack-attribution:start -->[\s\S]*?<!-- dtstack-attribution:end -->\s*/gi

function collectHtmlFiles(directory) {
  const files = []
  for (const entry of fs.readdirSync(directory, {withFileTypes: true})) {
    const entryPath = path.join(directory, entry.name)
    if (entry.isDirectory()) {
      files.push(...collectHtmlFiles(entryPath))
    } else if (entry.isFile() && entry.name.endsWith('.html')) {
      files.push(entryPath)
    }
  }
  return files
}

const files = collectHtmlFiles(targetDir)
let injected = 0
let skipped = 0

for (const file of files) {
  const original = fs.readFileSync(file, 'utf8')
  if (!/<\/head>/i.test(original)) {
    skipped += 1
    continue
  }

  const withoutPreviousBlock = original.replace(managedBlock, '\n')
  const block = '\n' + startMarker + '\n' + snippet + '\n' + endMarker + '\n'
  const updated = withoutPreviousBlock.replace(/\s*<\/head>/i, block + '</head>')

  if (updated !== original) {
    fs.writeFileSync(file, updated)
    injected += 1
  }
}

console.log('Analytics tags injected into ' + injected + ' HTML file(s) under ' + targetDir + '.')
if (skipped > 0) {
  console.log('Skipped ' + skipped + ' HTML file(s) without a </head> tag.')
}
