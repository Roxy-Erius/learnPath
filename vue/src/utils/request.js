import axios from 'axios';

const request = axios.create({
    baseURL: '', // 后端接口前缀
    timeout: 10000,
    headers: { 'Content-Type': 'application/json' }
});

// 请求拦截器：自动携带 JWT
request.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers.Authorization = token;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

// 响应拦截器：处理 401 未授权
request.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401) {
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            window.location.href = '/login';
        }
        return Promise.reject(error);
    }
);

export default request;