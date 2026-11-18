import assert from 'node:assert/strict';
import { once } from 'node:events';
import { test } from 'node:test';
import { createDiagnosticsFixture } from './network-diagnostics-fixture.mjs';

test('local diagnostics fixture serves the capped measurement protocol', async () => {
  const server = createDiagnosticsFixture();
  server.listen(0, '127.0.0.1');
  await once(server, 'listening');
  const origin = `http://127.0.0.1:${server.address().port}/v1/network`;
  try {
    assert.equal((await fetch(origin + '/latency')).status, 204);
    const download = await fetch(origin + '/download');
    assert.equal(download.headers.get('cache-control'), 'no-store');
    assert.equal(download.headers.get('content-encoding'), null);
    assert.equal((await download.arrayBuffer()).byteLength, 24 * 1024 * 1024);

    const upload = await fetch(origin + '/upload', {
      method: 'POST',
      headers: { 'Content-Type': 'application/octet-stream' },
      body: new Uint8Array(64 * 1024),
    });
    assert.deepEqual(await upload.json(), { schema: 1, receivedBytes: 64 * 1024 });
    const ip = await fetch(origin + '/public-ip');
    assert.equal((await ip.json()).ip, '203.0.113.24');
    assert.equal((await fetch(origin + '/other')).status, 404);
  } finally {
    server.close();
    server.closeAllConnections();
  }
});
