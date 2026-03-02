import request from '@/utils/request';

function toUrlSearchParams(obj) {
    const params = new URLSearchParams();
    for (const key in obj) {
        if (obj[key] !== null && obj[key] !== undefined) {
            params.append(key, obj[key]);
        }
    }
    return params;
}

// === 认证相关（JSON）===
export const login = (data) => request.post('/user/login', data);
export const register = (data) => request.post('/user/register', data);
export const resetPassword = (data) => request.post('/user/resetPassword', data);

// === 验证码相关（form-urlencoded）===
export const sendVerificationCode = (username, phone) =>
    request.post('/user/sendVerificationCode', toUrlSearchParams({ username, phone }), {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    });

export const forgetPassword = (username, phone, verificationCode) =>
    request.post(
        '/user/forgetPassword',
        toUrlSearchParams({ username, phone, verificationCode }),
        {
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        }
    );