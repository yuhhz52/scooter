import { publicClient, getAuthHeaders } from '@core/api/publicClient';
import { ENDPOINTS } from '@core/api/endpoints';

const withAuth = (config = {}) => ({
  ...config,
  headers: { ...config.headers, ...getAuthHeaders() },
});

const unwrap = (res) => res.data?.result ?? res.data;

export const orderService = {
  placeOrder(data) {
    return publicClient
      .post(ENDPOINTS.order, data, withAuth())
      .then((res) => unwrap(res));
  },

  checkoutFromCart(data) {
    return publicClient
      .post(ENDPOINTS.orderCheckout, data, withAuth())
      .then((res) => unwrap(res));
  },

  // Direct checkout for Buy Now flow - doesn't require cartId
  checkoutDirect(data) {
    return publicClient
      .post(ENDPOINTS.orderDirect, data, withAuth())
      .then((res) => unwrap(res));
  },

};

export const {
  placeOrder: placeOrderAPI,
  checkoutFromCart: checkoutFromCartAPI,
  checkoutDirect: checkoutDirectAPI
} = orderService;
