import React, { useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { saveTokens, isTokenValid } from '@shared/utils/jwt-helper';
import { publicClient } from '@core/api/publicClient';
import { cartService } from '@services/cart.service';
import { useTranslation } from '@shared/i18n/useTranslation.js';

const OAuth2LoginCallback = () => {
  const navigate = useNavigate();
  const { t } = useTranslation();

  useEffect(() => {
    // Complete the new login without sending or refreshing a previous account's token.
    const completeLogin = async () => {
      try {
        const { data } = await publicClient.get('/oauth2/tokens', { withCredentials: true });
        if (!data?.refreshToken || !isTokenValid(data.accessToken)) {
          throw new Error('Invalid Google login response');
        }
        saveTokens(data.accessToken, data.refreshToken);
      } catch {
        navigate('/v1/login', { replace: true, state: { googleLoginFailed: true } });
        return;
      }

      try {
        await cartService.mergeCart();
      } catch {
        console.warn('Cart merge failed after Google login');
      }
      navigate('/', { replace: true });
    };
    completeLogin();
  }, [navigate]);

  return (
    <div className="flex items-center justify-center min-h-screen">
      <div className="text-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
        <p className="text-gray-600">{t('auth.oauth.signingIn')}</p>
      </div>
    </div>
  );
}

export default OAuth2LoginCallback;
