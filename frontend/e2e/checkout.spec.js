import { test, expect } from '@playwright/test';

const api = 'http://127.0.0.1:18080/api';
const productId = '00000003-0000-0000-0000-000000000001';

for (const flow of ['direct', 'cart']) {
  test(`COD checkout via ${flow}`, async ({ page, request }) => {
    const login = await request.post(`${api}/auth/login`, {
      data: { userName: `${flow}@example.invalid`, password: 'CheckoutTest2027!' },
    });
    expect(login.ok(), `Login status ${login.status()}`).toBeTruthy();
    const { token, refreshToken } = await login.json();
    await page.addInitScript(({ token, refreshToken }) => {
      localStorage.setItem('accessToken', token);
      localStorage.setItem('refreshToken', refreshToken);
    }, { token, refreshToken });

    // Only allow the local UI and real test API. External media is unnecessary.
    await page.route('**/*', route => {
      const origin = new URL(route.request().url()).origin;
      return ['http://127.0.0.1:15175', 'http://127.0.0.1:18080'].includes(origin)
        ? route.continue() : route.abort();
    });
    await page.goto('/product/kukirin-g2-2026');
    if (flow === 'direct') {
      await page.locator('.horizon-pdp__buynow').click();
      await expect(page).toHaveURL(/\/buy-now\/checkout$/);
    } else {
      const added = page.waitForResponse(r => r.url() === `${api}/cart/items` && r.request().method() === 'POST');
      await page.locator('.horizon-pdp__atc').click();
      expect((await added).ok()).toBeTruthy();
      await page.goto('/cart-items');
      await page.locator('.horizon-cart-summary .horizon-cart-btn--primary').click();
      await expect(page).toHaveURL(/\/cart\/checkout$/);
    }

    await page.locator('label:has(input[value="COD"])').click();
    const submitted = page.waitForResponse(r => r.url() === `${api}/checkout/${flow}` && r.request().method() === 'POST');
    await page.locator('.kalles-checkout__actions button').click();
    const response = await submitted;
    expect(response.ok(), `Checkout status ${response.status()}`).toBeTruthy();
    const { orderId } = (await response.json()).result;
    await expect(page).toHaveURL(`/order-confirmed/${orderId}?status=success`);

    const history = await request.get(`${api}/orders/me`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    expect(history.ok()).toBeTruthy();
    const order = (await history.json()).result.find(item => item.id === orderId);
    expect(order).toMatchObject({
      paymentMethod: 'COD',
      orderItemList: [{ product: { id: productId }, quantity: 1 }],
    });
    expect(order.totalAmount).toBeGreaterThan(0);
    await expect(page.getByText(order.orderDisplayCode, { exact: true }).first()).toBeVisible();
  });
}
