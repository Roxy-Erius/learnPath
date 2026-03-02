// src/api/document.js
import request from '@/utils/request';

export const createDocument = (username, data) =>
    request.post(`/document/create/${username}`, data);

export const updateDocument = (username, documentId, data) =>
    request.post(`/document/update/${username}/${documentId}`, data);

export const getDocuments = (username, { keyword = '', pageNum = 1, pageSize = 10 }) =>
    request.get(`/document/getPage/${username}`, {
        params: { pageNum, pageSize, keyword }
    });

export const getOne = (documentId) =>
    request.get(`/document/getOne/${documentId}`);

export const deleteDocument = (documentId) =>
    request.delete(`/document/delete/${documentId}`);

export const saveSnapshot = (documentId, snapshot) => {
    return request({
        url: `/document/save/snapshot/${documentId}`,
        method: 'post',
        data: snapshot, // 直接传 Uint8Array，axios 会自动处理为二进制
        headers: {
            'Content-Type': 'application/octet-stream'
        }
    })
}