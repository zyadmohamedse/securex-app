const MiB = 1024 * 1024;
const DOWNLOAD_BYTES = 24 * MiB;
const UPLOAD_BYTES = 8 * MiB;
const headers = {
  'Cache-Control': 'no-store, no-transform',
  'X-Content-Type-Options': 'nosniff'
};

const status = code => new Response(null, { status: code, headers });

function download() {
  let remaining = DOWNLOAD_BYTES;
  const body = new ReadableStream({
    pull(controller) {
      const size = Math.min(remaining, 64 * 1024);
      controller.enqueue(crypto.getRandomValues(new Uint8Array(size)));
      remaining -= size;
      if (remaining === 0) controller.close();
    }
  });
  return new Response(body, {
    headers: { ...headers, 'Content-Type': 'application/octet-stream', 'Content-Length': String(DOWNLOAD_BYTES) }
  });
}

async function upload(request) {
  if (request.headers.get('Content-Type') !== 'application/octet-stream') return status(415);
  if (!request.body || request.headers.get('Content-Length') !== String(UPLOAD_BYTES)) return status(413);
  const reader = request.body.getReader();
  let received = 0;
  const timer = setTimeout(() => { void reader.cancel().catch(() => {}); }, 8_000);
  try {
    for (;;) {
      const { done, value } = await reader.read();
      if (done) break;
      received += value.byteLength;
      if (received > UPLOAD_BYTES) {
        await reader.cancel();
        return status(413);
      }
    }
    if (received !== UPLOAD_BYTES) return status(400);
    return Response.json({ schema: 1, receivedBytes: received }, { headers });
  } catch {
    return status(400);
  } finally {
    clearTimeout(timer);
    reader.releaseLock();
  }
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const action = url.pathname.split('/').at(-1);
    if (url.search || url.pathname !== '/v1/network/' + action ||
        !['download', 'upload', 'latency', 'public-ip'].includes(action)) return status(404);
    if (request.method !== (action === 'upload' ? 'POST' : 'GET')) return status(405);

    // Cloudflare supplies the address and metadata at its edge. Read only direct app requests.
    const ip = request.headers.get('CF-Connecting-IP');
    if (!ip || !/^[0-9a-f:.]{3,45}$/i.test(ip) || !request.cf || request.headers.has('CF-Worker')) {
      return status(503);
    }
    const limit = action === 'upload' || action === 'download' ? env.TRANSFERS : env.LOOKUPS;
    if (!limit) return status(503);
    const { success } = await limit.limit({ key: ip });
    if (!success) return status(429);

    if (action === 'latency') return status(204);
    if (action === 'download') return download();
    if (action === 'upload') return upload(request);

    const { country, asn, asOrganization } = request.cf;
    return Response.json({
      schema: 1,
      ip,
      countryCode: typeof country === 'string' && /^[A-Z]{2}$/.test(country) && country !== 'XX' ? country : null,
      asn: Number.isInteger(asn) && asn > 0 && asn <= 0xffffffff ? asn : null,
      organization: typeof asOrganization === 'string' ? asOrganization.slice(0, 120) : null
    }, { headers });
  }
};
