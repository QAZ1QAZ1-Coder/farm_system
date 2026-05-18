import os
import requests
import json

# 后端上传接口
UPLOAD_URL = 'http://192.168.88.1:9090/files/upload'

# 本地图片文件夹
IMAGE_DIR = 'E:\java-spring-boot\javaEE 2025\farm_system\files\菌类'

# 数据库连接信息
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '123456',
    'database': 'farm_system'
}

def upload_image(file_path):
    """上传单个图片到后端"""
    try:
        with open(file_path, 'rb') as f:
            files = {'file': (os.path.basename(file_path), f)}
            response = requests.post(UPLOAD_URL, files=files)
            if response.status_code == 200:
                data = response.json()
                if data.get('code') == '200' or data.get('code') == 200:
                    return data.get('data')
                else:
                    print(f"上传失败: {data.get('msg')}")
            else:
                print(f"HTTP错误: {response.status_code}")
    except Exception as e:
        print(f"上传异常: {str(e)}")
    return None

def process_images():
    """处理文件夹中的所有图片"""
    if not os.path.exists(IMAGE_DIR):
        print(f"文件夹不存在: {IMAGE_DIR}")
        return
    
    uploaded = []
    for filename in os.listdir(IMAGE_DIR):
        if filename.endswith(('.jpg', '.jpeg', '.png', '.gif')):
            file_path = os.path.join(IMAGE_DIR, filename)
            print(f"上传: {filename}")
            url = upload_image(file_path)
            if url:
                uploaded.append({'filename': filename, 'url': url})
                print(f"成功: {url}")
            else:
                print(f"失败: {filename}")
    
    # 保存上传结果
    with open('uploaded_images.json', 'w', encoding='utf-8') as f:
        json.dump(uploaded, f, ensure_ascii=False, indent=2)
    
    print(f"\n上传完成，共处理 {len(uploaded)} 个文件")
    return uploaded

if __name__ == "__main__":
    process_images()
