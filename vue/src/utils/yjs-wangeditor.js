// src/utils/yjs-wangeditor.js
import { Editor } from '@wangeditor/editor-for-vue';

/**
 * 手动将 WangEditor 与 Yjs 绑定
 * @param {Editor} editor - WangEditor 实例
 * @param {Y.Text} ytext - Yjs Text 实例
 */
export function bindWangEditorWithYjs(editor, ytext) {
    // 1. 初始化编辑器内容
    editor.setHtml(ytext.toString());

    // 2. 监听编辑器内容变化，同步到 Yjs
    const changeHandler = () => {
        const newContent = editor.getHtml();
        if (newContent !== ytext.toString()) {
            ytext.delete(0, ytext.length);
            ytext.insert(0, newContent);
        }
    };
    editor.on('change', changeHandler);

    // 3. 监听 Yjs 内容变化，同步到编辑器
    const observer = () => {
        editor.setHtml(ytext.toString());
    };
    ytext.observe(observer);

    // 4. 返回销毁函数
    return () => {
        ytext.unobserve(observer);
        editor.off('change', changeHandler);
    };
}