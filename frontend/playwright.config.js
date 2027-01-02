import { defineConfig } from '@playwright/test';
import { env } from 'node:process';

const baseURL = 'http://127.0.0.1:15175';

export default defineConfig({
  testDir: './e2e',
  workers: 1,
  forbidOnly: !!env.CI,
  use: { baseURL, channel: env.PLAYWRIGHT_CHANNEL },
  webServer: {
    command: 'npm run dev -- --host 127.0.0.1 --port 15175 --strictPort',
    env: { VITE_API_BASE_URL: 'http://127.0.0.1:18080' },
    url: baseURL,
    timeout: 60000,
  },
});
