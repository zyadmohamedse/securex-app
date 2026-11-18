import { randomBytes } from 'node:crypto';
import { createServer } from 'node:http';
import { pathToFileURL } from 'node:url';

const uploadLimit = 8 * 1024 * 1024;
const downloadSize = 24 * 1024 * 1024;

export function createDiagnosticsFixture() {
  const payload = randomBytes(downloadSize);
  const server = createServer((req, res) => {
    res.setHeader('Cache-Control', 'no-store');
    function json(status, body) {
      res.writeHead(status, { 'Content-Type': 'application/json' });
      res.end(JSON.stringify(body));
    }
    const route = `${req.method} ${req.url}`;
    switch (route) {
      case 'GET /v1/network/latency':
        res.writeHead(204).end();
        break;
      case 'GET /v1/network/download':
        res.writeHead(200, {
          'Content-Type': 'application/octet-stream',
          'Content-Length': payload.length,
        }).end(payload);
        break;
      case 'POST /v1/network/upload': {
        const length = Number(req.headers['content-length']);
        if (length > uploadLimit) {
          res.setHeader('Connection', 'close');
          json(413, { schema: 1, error: 'LIMIT_EXCEEDED' });
          break;
        }
        if (!Number.isSafeInteger(length) || length < 1 ||
            req.headers['content-type'] !== 'application/octet-stream') {
          res.setHeader('Connection', 'close');
          json(400, { schema: 1, error: 'INVALID_REQUEST' });
          break;
        }
        let received = 0;
        req.on('error', () => res.destroy());
        req.on('data', chunk => { received += chunk.length; });
        req.on('end', () => {
          if (received !== length) {
            json(400, { schema: 1, error: 'INVALID_REQUEST' });
            return;
          }
          json(200, { schema: 1, receivedBytes: received });
        });
        break;
      }
      case 'GET /v1/network/public-ip':
        // A synthetic address allows local contract testing without sending a real IP anywhere.
        json(200, { schema: 1, ip: '203.0.113.24', countryCode: null, asn: null, organization: null });
        break;
      default:
        json(404, { schema: 1, error: 'INVALID_REQUEST' });
    }
  });
  server.maxConnections = 4;
  server.requestTimeout = 15_000;
  server.setTimeout(15_000, socket => socket.destroy());
  return server;
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  createDiagnosticsFixture().listen(8787, '127.0.0.1', () => {
    console.log('SecureX synthetic fixture on 127.0.0.1:8787');
  });
}
