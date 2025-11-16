import axios from "axios";
import { ElMessage } from "element-plus";
import router from '@/router'; // 确保引入router实例

const request = axios.create({
    baseURL: 'http://localhost:8088',
    timeout: 30000
});

// 请求拦截器
request.interceptors.request.use(config => {
    config.headers['Content-Type'] = 'application/json;charset=utf-8';

    // 添加token到请求头
    const token = localStorage.getItem('userToken');
    if (token) {
        config.headers['Authorization'] = 'Bearer ' + token;
    }

    return config;
}, error => {
    return Promise.reject(error);
});

// 响应拦截器
request.interceptors.response.use(
    response => {
        // 如果是返回的文件，直接返回response对象
        if (response.config.responseType === 'blob') {
            return response;
        }

        let res = response.data;

        // 兼容服务端返回的字符串数据
        if (typeof res === 'string') {
            try {
                res = res ? JSON.parse(res) : res;
            } catch (e) {
                // 解析失败则保持原样
                console.error('响应数据解析JSON失败', e);
            }
        }

        // 处理认证失败
        if (res && res.code === 401) {
            handleUnauthorized();
            return Promise.reject(new Error('登录已过期'));
        }

        // 处理其他错误状态码
        if (res && res.code !== 200) {
            const errorMsg = res.message || '请求失败';
            ElMessage.error(errorMsg);
            return Promise.reject(new Error(errorMsg));
        }

        return res;
    },
    error => {
        // 处理HTTP错误状态码
        if (error.response) {
            // 401 Unauthorized
            if (error.response.status === 401) {
                handleUnauthorized();
            }
            // 403 Forbidden
            else if (error.response.status === 403) {
                ElMessage.error('权限不足，无法访问');
            }
            // 404 Not Found
            else if (error.response.status === 404) {
                ElMessage.error('请求的资源不存在');
            }
            // 500 Internal Server Error
            else if (error.response.status >= 500) {
                ElMessage.error('服务器内部错误，请稍后重试');
            }
            // 其他错误
            else {
                ElMessage.error(`请求错误: ${error.response.status}`);
            }
        } else if (error.request) {
            // 请求已发出但没有响应
            if (error.code === 'ECONNABORTED') {
                ElMessage.error('请求超时，请检查网络连接');
            } else {
                ElMessage.error('网络错误，请检查网络连接');
            }
        } else {
            // 请求配置错误
            ElMessage.error('请求配置错误');
        }

        return Promise.reject(error);
    }
);

// 处理未授权错误
function handleUnauthorized() {
    ElMessage.error('登录已过期，请重新登录');
    localStorage.removeItem('userToken');
    localStorage.removeItem('userInfo');

    // 使用router跳转而不是window.location，避免页面刷新
    router.push({
        path: '/login',
        query: { redirect: router.currentRoute.value.fullPath }
    });
}

// 登录相关API
export const authAPI = {
    // 发送验证码
    sendCode: (phone) => request.post('/auth/send-code', { phone }),
    // 登录
    login: (username, password) => request.post('/login', {username, password }),
    // 验证token
    verifyToken: () => request.get('/auth/verify'),
    // 刷新token
    refreshToken: (refreshToken) => request.post('/auth/refresh', { refreshToken })
};

export default request;