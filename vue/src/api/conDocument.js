// src/api/conDocument.js
import request from '@/utils/request';
import { useUserStore } from '@/stores/user';

const userStore = useUserStore();

export const invite = (invitee, documentId) =>
    request.post(`/conDocument/invite/${userStore.user?.username}/${invitee}/${documentId}`);

export const getAllInvitation = (username, { keyword = '', pageNum = 1, pageSize = 10 }) =>
    request.get(`/conDocument/getAllInvitation/${username}`, {
        params: { pageNum, pageSize, keyword }
    });

export const acceptInvitation = (invitationId) =>
    request.get(`/conDocument/acceptInvitation/${invitationId}`);