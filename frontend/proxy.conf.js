const fs = require('node:fs');
const path = require('node:path');

// Lê um arquivo .env simples (CHAVE=valor), ignorando comentários.
function readEnvFile(envPath) {
  if (!fs.existsSync(envPath)) {
    return {};
  }

  const values = {};
  for (const line of fs.readFileSync(envPath, 'utf8').split(/\r?\n/)) {
    const match = line.match(/^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*)\s*$/);
    if (match && !line.trimStart().startsWith('#')) {
      values[match[1]] = match[2].replace(/^['"]|['"]$/g, '');
    }
  }
  return values;
}

// O backend lê backend/.env (spring-dotenv e Docker Compose). O proxy usa o mesmo
// arquivo, com fallback para um .env na raiz do repositório.
// Variáveis de ambiente exportadas no terminal têm prioridade sobre os arquivos.
const backendEnv = readEnvFile(path.resolve(__dirname, '..', 'backend', '.env'));
const rootEnv = readEnvFile(path.resolve(__dirname, '..', '.env'));
const env = { ...rootEnv, ...backendEnv };

const backendPort =
  process.env.BACKEND_PORT || env.BACKEND_PORT || env.SERVER_PORT || '8083';
const backendHost = process.env.BACKEND_HOST || env.BACKEND_HOST || 'localhost';

module.exports = {
  '/api': {
    target: `http://${backendHost}:${backendPort}`,
    secure: false,
  },
};
