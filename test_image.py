import requests

# 测试图片预览
TEST_IMAGES = [
    '香菇.jpg',
    '金针菇.jpg',
    '平菇.jpg',
    '杏鲍菇.jpg'
]

BASE_URL = 'http://192.168.88.1:9090/files/preview/'

def test_image_load():
    """测试图片加载"""
    for img in TEST_IMAGES:
        url = BASE_URL + img
        print(f"测试: {url}")
        try:
            response = requests.get(url, timeout=5)
            if response.status_code == 200:
                print(f"✓ 成功: {img} - 大小: {len(response.content)} bytes")
            else:
                print(f"✗ 失败: {img} - 状态码: {response.status_code}")
        except Exception as e:
            print(f"✗ 异常: {img} - {str(e)}")

if __name__ == "__main__":
    test_image_load()
