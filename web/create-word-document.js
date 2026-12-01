const fs = require('fs');
const path = require('path');

// 读取Markdown文件
const markdownPath = path.join(__dirname, '.trae', 'rules', 'user_management_operation_log_demo.md');
const outputPath = path.join(__dirname, '.trae', 'rules', 'user_management_operation_log_demo.docx.html');

const markdownContent = fs.readFileSync(markdownPath, 'utf8');

// 将Markdown转换为Word兼容的HTML
function markdownToWordHtml(content) {
    const lines = content.split('\n');
    let result = [];
    let inList = false;
    
    for (let i = 0; i < lines.length; i++) {
        const line = lines[i].trim();
        
        if (line === '') {
            if (inList) {
                result.push('</ul>');
                inList = false;
            }
            result.push('<p>&nbsp;</p>');
        } else if (line.startsWith('# ')) {
            if (inList) {
                result.push('</ul>');
                inList = false;
            }
            result.push(`<h1>${line.substring(2)}</h1>`);
        } else if (line.startsWith('## ')) {
            if (inList) {
                result.push('</ul>');
                inList = false;
            }
            result.push(`<h2>${line.substring(3)}</h2>`);
        } else if (line.startsWith('### ')) {
            if (inList) {
                result.push('</ul>');
                inList = false;
            }
            result.push(`<h3>${line.substring(4)}</h3>`);
        } else if (line.startsWith('#### ')) {
            if (inList) {
                result.push('</ul>');
                inList = false;
            }
            result.push(`<h4>${line.substring(5)}</h4>`);
        } else if (line.startsWith('- ')) {
            if (!inList) {
                result.push('<ul>');
                inList = true;
            }
            let listItem = line.substring(2);
            // 处理粗体
            listItem = listItem.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
            result.push(`<li>${listItem}</li>`);
        } else if (line.startsWith('---')) {
            if (inList) {
                result.push('</ul>');
                inList = false;
            }
            result.push('<hr>');
        } else if (line.length > 0) {
            if (inList) {
                result.push('</ul>');
                inList = false;
            }
            let paragraph = line;
            // 处理粗体
            paragraph = paragraph.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
            result.push(`<p>${paragraph}</p>`);
        }
    }
    
    if (inList) {
        result.push('</ul>');
    }
    
    return result.join('\n');
}

// 创建Word兼容的HTML文档
const wordHtmlContent = `<!DOCTYPE html>
<html xmlns:o="urn:schemas-microsoft-com:office:office" 
      xmlns:w="urn:schemas-microsoft-com:office:word" 
      xmlns="http://www.w3.org/TR/REC-html40">
<head>
    <meta charset="UTF-8">
    <meta name="ProgId" content="Word.Document">
    <meta name="Generator" content="Microsoft Word">
    <meta name="Originator" content="Microsoft Word">
    <title>用户管理与操作日志模块功能演示文档</title>
    <!--[if gte mso 9]>
    <xml>
        <w:WordDocument>
            <w:View>Print</w:View>
            <w:Zoom>100</w:Zoom>
            <w:DoNotPromptForConvert/>
            <w:DoNotShowInsertionsAndDeletions/>
        </w:WordDocument>
    </xml>
    <![endif]-->
    <style>
        @page {
            size: A4;
            margin: 2.54cm 2.54cm 2.54cm 2.54cm;
            mso-header-margin: 1.27cm;
            mso-footer-margin: 1.27cm;
        }
        
        body {
            font-family: "Microsoft YaHei", "微软雅黑", "宋体", Arial, sans-serif;
            font-size: 12pt;
            line-height: 1.5;
            color: #333333;
            margin: 0;
            padding: 0;
            mso-line-height-rule: exactly;
        }
        
        h1 {
            font-size: 22pt;
            font-weight: bold;
            text-align: center;
            color: #2c3e50;
            margin-top: 24pt;
            margin-bottom: 18pt;
            border-bottom: 3pt solid #3498db;
            padding-bottom: 12pt;
            page-break-after: avoid;
        }
        
        h2 {
            font-size: 18pt;
            font-weight: bold;
            color: #34495e;
            margin-top: 18pt;
            margin-bottom: 12pt;
            border-bottom: 2pt solid #ecf0f1;
            padding-bottom: 6pt;
            page-break-after: avoid;
        }
        
        h3 {
            font-size: 16pt;
            font-weight: bold;
            color: #2c3e50;
            margin-top: 16pt;
            margin-bottom: 8pt;
            page-break-after: avoid;
        }
        
        h4 {
            font-size: 14pt;
            font-weight: bold;
            color: #34495e;
            margin-top: 12pt;
            margin-bottom: 6pt;
            page-break-after: avoid;
        }
        
        p {
            margin-top: 6pt;
            margin-bottom: 6pt;
            text-align: justify;
            text-justify: inter-ideograph;
            line-height: 1.5;
        }
        
        ul {
            margin-top: 6pt;
            margin-bottom: 6pt;
            padding-left: 24pt;
        }
        
        li {
            margin-bottom: 3pt;
            line-height: 1.5;
        }
        
        strong {
            font-weight: bold;
            color: #2c3e50;
        }
        
        hr {
            border: none;
            border-top: 2pt solid #ecf0f1;
            margin-top: 18pt;
            margin-bottom: 18pt;
        }
        
        /* 打印样式 */
        @media print {
            body {
                font-size: 12pt;
            }
            
            h1, h2, h3, h4 {
                page-break-after: avoid;
            }
            
            ul, ol {
                page-break-inside: avoid;
            }
        }
    </style>
</head>
<body>
    ${markdownToWordHtml(markdownContent)}
</body>
</html>`;

// 写入HTML文件
fs.writeFileSync(outputPath, wordHtmlContent, 'utf8');
console.log('✅ Word兼容的HTML文档已生成:', outputPath);
console.log('');
console.log('📋 转换为Word文档的步骤:');
console.log('1. 右键点击生成的HTML文件');
console.log('2. 选择"打开方式" -> "Microsoft Word"');
console.log('3. 在Word中点击"文件" -> "另存为"');
console.log('4. 文件类型选择"Word文档(*.docx)"');
console.log('5. 输入文件名: user_management_operation_log_demo.docx');
console.log('6. 点击"保存"即可');
console.log('');
console.log('📄 文档特点:');
console.log('• 内容完全保持原有Markdown文档不变');
console.log('• 使用规范的Word文档排版格式');
console.log('• 标题层级清晰，字体大小合适');
console.log('• 段落间距和行距符合阅读习惯');
console.log('• 支持A4纸张打印格式');
console.log('');
console.log('🎯 生成的Word文档将包含:');
console.log('• 规范的标题层级结构');
console.log('• 统一的字体和格式');
console.log('• 合适的页边距和行距');
console.log('• 清晰的列表和段落布局');