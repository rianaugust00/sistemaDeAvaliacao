# Infraestrutura

## 1. Ambientes

| Ambiente | Onde | Como sobe |
|---|---|---|
| Desenvolvimento | Máquina local | `docker compose up -d postgres` + backend e frontend rodando localmente |
| Produção | Nuvem (VPS) | `docker compose -f docker-compose.prod.yml up -d` |

## 2. Provedor de nuvem

| Opção | Prós | Contras |
|---|---|---|
| **VPS no Brasil com Docker** (ex.: Hostinger VPS, AWS Lightsail São Paulo, Magalu Cloud) | Custo fixo e baixo; dados no Brasil (LGPD, latência baixa para os tablets); você aprende Docker/Linux | Você cuida de atualizações e backup |
| PaaS (ex.: Railway, Render) | Zero servidor para administrar; deploy por `git push` | Cobrança em dólar e variável; servidores fora do Brasil |

**Recomendação: VPS no Brasil** com 2 vCPU e 4 GB de RAM (Spring Boot + PostgreSQL cabem com folga para uma unidade). Confirme preços atuais antes de contratar. A escolha final fica com você — a configuração abaixo funciona em qualquer VPS Linux.

Também é necessário um **domínio** (ex.: `avaliacao.seudominio.com.br`) apontando para a VPS.

## 3. Produção

```mermaid
flowchart LR
    I[Internet] -->|443| C[Caddy]
    subgraph VPS [VPS - Docker Compose]
      C -->|/api| B[backend:8080]
      C -->|/| S[frontend estático]
      B --> P[(postgres:5432<br/>volume persistente)]
      K[backup diário] --> P
    end
    K -->|pg_dump| O[(Armazenamento externo<br/>ex.: Cloudflare R2 / Backblaze B2)]
```

- **Caddy** emite e renova o certificado HTTPS automaticamente.
- Só as portas 80 e 443 ficam abertas (firewall `ufw`); o PostgreSQL **não** é exposto.
- **Backup**: `pg_dump` diário compactado, enviado para armazenamento externo, retenção de 30 dias. Testar a restauração uma vez por mês.
- **Monitoramento**: `GET /actuator/health` checado por um serviço de uptime (ex.: UptimeRobot) com alerta por e-mail.
- **Deploy**: GitHub Actions constrói as imagens, publica no GitHub Container Registry e, via SSH, roda `docker compose pull && docker compose up -d` na VPS.

## 4. Docker

| Arquivo | Conteúdo |
|---|---|
| `backend/Dockerfile` | Build em múltiplos estágios: Maven → JRE 25 enxuto; roda como usuário não-root |
| `frontend/Dockerfile` | Build do Vite → arquivos estáticos copiados para a imagem do Caddy |
| `docker-compose.yml` | Dev: `postgres` (porta 5432 local), opcionalmente `backend` e `frontend` |
| `docker-compose.prod.yml` | Prod: `caddy`, `backend`, `postgres`, `backup` |
| `Caddyfile` | Domínio, proxy de `/api/*` e `/actuator/health` para o backend, SPA com fallback para `index.html` |

## 5. Variáveis de ambiente

Documentadas em `.env.example` (o `.env` real **nunca** vai para o git).

| Variável | Exemplo | Uso |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://postgres:5432/avaliacao` | Conexão do backend |
| `DB_USUARIO` / `DB_SENHA` | `avaliacao` / `…` | Credenciais do banco |
| `JWT_SEGREDO` | 64+ caracteres aleatórios | Assinatura do token de sessão |
| `JWT_EXPIRACAO_HORAS` | `12` | Duração da sessão do admin |
| `ADMIN_EMAIL` / `ADMIN_SENHA` | `…` | Primeiro admin, criado só se não existir nenhum usuário |
| `APP_URL_PUBLICA` | `https://avaliacao.seudominio.com.br` | Montar URLs do QR code e do tablet |
| `CORS_ORIGENS` | `http://localhost:5173` | Apenas em desenvolvimento |
| `DOMINIO` | `avaliacao.seudominio.com.br` | Usado pelo Caddy |
| `BACKUP_*` | `…` | Destino e credenciais do backup |

## 6. Integração contínua (GitHub Actions)

- **Pull request / push**: `./mvnw verify` (com Testcontainers), `npm ci && npm run lint && npm run test && npm run build`.
- **Push na `main`**: CI + build e publicação das imagens + deploy (habilitado na fase F5).

## 7. Tablets

1. Android 10"+ com limitador de carga da bateria ativado (ex.: "proteger bateria" na Samsung).
2. Instalar um app de quiosque (ex.: Fully Kiosk Browser) com a URL `https://<dominio>/t/<token-do-quarto>`.
3. Configurar: tela sempre ligada, brilho reduzido fora de uso, bloqueio de saída do app com senha, recarregar a página se ficar offline.
4. Fixar com suporte de parede com trava e cabo embutido.
5. Wi-Fi exclusivo para os tablets (rede separada da rede de hóspedes) — recomendado.

O passo a passo detalhado será escrito em `docs/manual-tablet.md` na tarefa T-52.
