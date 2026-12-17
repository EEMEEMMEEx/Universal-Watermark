const REPO = 'EEMEEMMEEx/Universal-Watermark';
const API_URL = `https://api.github.com/repos/${REPO}/releases/latest`;

async function resolveLatestGitHubRelease() {
  const badge = document.getElementById('releaseBadge');
  const apkBtn = document.getElementById('downloadApkBtn');
  const apkLabel = document.getElementById('downloadApkLabel');
  const checksumBtn = document.getElementById('checksumBtn');
  const notesBody = document.getElementById('releaseNotesBody');
  const meta = document.getElementById('releaseMeta');

  try {
    const res = await fetch(API_URL, {
      headers: { Accept: 'application/vnd.github+json' }
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    const tag = data.tag_name || 'latest';
    const assets = Array.isArray(data.assets) ? data.assets : [];
    const apk = assets.find((a) => a.name && a.name.toLowerCase().endsWith('.apk'));
    const sha = assets.find((a) => a.name && a.name.toLowerCase().endsWith('.sha256'));

    if (badge) badge.textContent = `Latest release: ${tag}`;
    if (apk && apkBtn && apkLabel) {
      apkBtn.href = apk.browser_download_url;
      apkLabel.textContent = `Download ${tag} APK`;
      const mb = apk.size ? ` · ${(apk.size / (1024 * 1024)).toFixed(1)} MB` : '';
      if (meta) meta.textContent = `Android 8.0+ (API 26)${mb} · Signed Release APK`;
    }
    if (sha && checksumBtn) {
      checksumBtn.href = sha.browser_download_url;
    } else if (checksumBtn && data.html_url) {
      checksumBtn.href = data.html_url;
    }
    if (notesBody) {
      notesBody.textContent = (data.body || 'No release notes provided.').trim();
    }
  } catch (err) {
    if (badge) badge.textContent = 'View releases on GitHub';
    if (notesBody) {
      notesBody.textContent = 'Unable to load release notes automatically. Visit GitHub Releases for the latest signed APK.';
    }
  }
}

document.addEventListener('DOMContentLoaded', resolveLatestGitHubRelease);
