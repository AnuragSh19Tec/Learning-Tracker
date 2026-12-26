#!/usr/bin/env node
// Prints the newest installed Unslop detect.mjs path, or exits 1 if none is found.
import fs from 'node:fs'
import os from 'node:os'
import path from 'node:path'

const roots = [
  path.join(os.homedir(), '.cursor', 'plugins', 'cache', 'unslop'),
  path.join(os.homedir(), '.cursor', 'plugins', 'marketplaces'),
]

function walk(dir, hits, depth = 0) {
  if (depth > 8 || !fs.existsSync(dir)) {
    return
  }
  let entries
  try {
    entries = fs.readdirSync(dir, { withFileTypes: true })
  } catch {
    return
  }
  for (const entry of entries) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) {
      if (entry.name === 'node_modules' || entry.name === '.git') {
        continue
      }
      walk(full, hits, depth + 1)
      continue
    }
    if (entry.name === 'detect.mjs' && full.replaceAll('\\', '/').includes('/skills/audit/scripts/')) {
      hits.push(full)
    }
  }
}

const hits = []
for (const root of roots) {
  walk(root, hits)
}

if (hits.length === 0) {
  process.stderr.write('Unslop detector not found. Install the Unslop plugin, then retry.\n')
  process.exit(1)
}

hits.sort((a, b) => fs.statSync(b).mtimeMs - fs.statSync(a).mtimeMs)
process.stdout.write(`${hits[0]}\n`)
