import assert from 'node:assert/strict';
import test from 'node:test';
import worker from './worker.mjs';

const ok = { limit: async () => ({ success: true }) };
const env = { LOOKUPS: ok, TRANSFERS: ok };
function edgeRequest(path, options = {}, metadata = {}) {
  const req = new Request('https://measure.example/v1/network/' + path, options);
  req.headers.set('CF-Connecting-IP', '203.0.113.7');
  req.cf = metadata;
  return req;
}
test('egress reports the edge address and optional metadata', async () => {
  const response = await worker.fetch(edgeRequest('public-ip', {}, {
    country: 'EG', asn: 123, asOrganization: 'Example'
  }), env);
  assert.equal(response.status, 200);
  assert.deepEqual(await response.json(), {
    schema: 1, ip: '203.0.113.7', countryCode: 'EG', asn: 123, organization: 'Example'
  });
  assert.match(response.headers.get('Cache-Control'), /no-store/);
});
test('latency is an empty response and a rate limit is enforced', async () => {
  assert.equal((await worker.fetch(edgeRequest('latency'), env)).status, 204);
  const denied = { limit: async () => ({ success: false }) };
  assert.equal((await worker.fetch(edgeRequest('latency'), { ...env, LOOKUPS: denied })).status, 429);
  assert.equal((await worker.fetch(edgeRequest('latency?x=1'), env)).status, 404);
});
test('download and upload respect the exact byte contract', async () => {
  const down = await worker.fetch(edgeRequest('download'), env);
  assert.equal((await down.arrayBuffer()).byteLength, 24 * 1024 * 1024);
  const size = 8 * 1024 * 1024;
  const up = await worker.fetch(edgeRequest('upload', {
    method: 'POST', body: new Uint8Array(size),
    headers: { 'Content-Length': String(size), 'Content-Type': 'application/octet-stream' }
  }), env);
  assert.deepEqual(await up.json(), { schema: 1, receivedBytes: size });
  assert.equal((await worker.fetch(edgeRequest('upload', { method: 'POST' }), env)).status, 415);
});
