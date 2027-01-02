import { test, expect } from '@playwright/test';
import { Buffer } from 'node:buffer';

const api = 'http://127.0.0.1:18080';

test('Google sign-in starts at Spring and returns through the React callback', async ({ page }) => {
  await page.route(`${api}/oauth2/authorization/google`, route =>
    route.fulfill({ status: 200, contentType: 'text/plain', body: 'Test provider' })
  );
  await page.goto('/v1/login');
  await page.getByRole('button', { name: /Google/ }).click();
  await expect(page).toHaveURL(`${api}/oauth2/authorization/google`);

  // Only the frontend decoder consumes this fixture. Stub all API traffic.
  const payload = Buffer.from(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + 300 }));
  const accessToken = `fixture.${payload.toString('base64url')}.fixture`;
  await page.route(`${api}/api/**`, route => route.fulfill({ json: { result: [] } }));
  await page.route(`${api}/oauth2/tokens`, route =>
    route.fulfill({ json: { accessToken, refreshToken: 'fixture' } })
  );
  const merge = page.waitForRequest(`${api}/api/cart/merge`);
  await page.goto('/oauth2/callback');
  expect((await merge).method()).toBe('POST');
  await expect(page).toHaveURL('/');
  expect(await page.evaluate(() => localStorage.getItem('accessToken'))).toBe(accessToken);
});

test('missing Google login cookies return the user to login with an error', async ({ page }) => {
  await page.route(`${api}/oauth2/tokens`, route => route.fulfill({ status: 404 }));
  await page.goto('/oauth2/callback');
  await expect(page).toHaveURL('/v1/login');
  await expect(page.getByRole('alert')).toContainText('Google');
});
