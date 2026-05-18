<template>
	<view class="container">
		<!-- 主内容区 -->
		<main class="main-content">
			<!-- 头像区域 -->
			<section class="avatar-section" @click="chooseAvatar">
				<view class="avatar-wrapper">
					<image class="avatar-image" :src="getAvatarUrl(formData.avatar)" mode="aspectFill"></image>
					<view class="avatar-camera">
						<uni-icons type="camera" size="24" color="#ffffff"></uni-icons>
					</view>
				</view>
				<text class="avatar-hint">点击更换头像</text>
			</section>

			<!-- 表单区域 -->
			<form class="form-section">
				<!-- 名字 -->
				<view class="form-item" @click="goToEdit('name')">
					<view class="form-label">名字</view>
					<view class="form-value">
						<text>{{ formData.name || '请输入名字' }}</text>
						<uni-icons type="right" size="24" color="#999"></uni-icons>
					</view>
				</view>

				<!-- 简介 -->
				<view class="form-item" @click="goToEdit('bio')">
					<view class="form-label">简介</view>
					<view class="form-value">
						<text>{{ formData.bio || '介绍喜好、个性或@你的亲友' }}</text>
						<uni-icons type="right" size="24" color="#999"></uni-icons>
					</view>
				</view>

				<!-- 性别 -->
				<view class="form-item" @click="showGenderPicker">
					<view class="form-label">性别</view>
					<view class="form-value">
						<text>{{ genderText }}</text>
						<uni-icons type="right" size="24" color="#999"></uni-icons>
					</view>
				</view>

				<!-- 生日 -->
				<view class="form-item" @click="showBirthdayPicker">
					<view class="form-label">生日</view>
					<view class="form-value">
						<text>{{ formData.birthday || '生日当天会收到祝福' }}</text>
						<uni-icons type="right" size="24" color="#999"></uni-icons>
					</view>
				</view>

				<!-- 账号 -->
				<view class="form-item" @click="goToEdit('username')">
					<view class="form-label">账号</view>
					<view class="form-value">
						<text>{{ formData.username || '设置账号' }}</text>
						<uni-icons type="right" size="24" color="#999"></uni-icons>
					</view>
				</view>
			</form>

			<!-- 性别选择-->
			<view class="gender-picker" v-if="showGenderSelector" @tap="closeGenderSelector">
				<view class="picker-content" @tap.stop>
					<view class="picker-title">选择性别</view>
					<view class="picker-options">
						<view class="picker-option" @click="selectGender('男')">
							<text>男</text>
						</view>
						<view class="picker-option" @click="selectGender('女')">
							<text>女</text>
						</view>
						<view class="picker-option" @click="selectGender('不展示')">
							<text>不展示</text>
						</view>
					</view>
					<view class="picker-cancel" @click="closeGenderSelector">
						<text>取消</text>
					</view>
				</view>
			</view>

			<!-- 生日选择-->
			<view class="birthday-picker" v-if="showBirthdaySelector" @tap="closeBirthdaySelector">
				<view class="picker-content" @tap.stop>
					<view class="picker-title">选择生日</view>
					<view class="date-picker">
						<picker mode="date" :value="birthdayValue" start="1900-01-01" end="2026-12-31" @change="onBirthdayChange">
							<view class="picker-option">
								<text>{{ birthdayValue || '请选择生日' }}</text>
							</view>
						</picker>
					</view>
					<view class="picker-buttons">
						<view class="picker-btn cancel" @click="closeBirthdaySelector">取消</view>
						<view class="picker-btn confirm" @click="confirmBirthday">确定</view>
					</view>
				</view>
			</view>

			<!-- 编辑弹窗 -->
			<view class="edit-modal" v-if="showEditModal" @tap="closeEditModal">
				<view class="modal-content" @tap.stop>
					<view class="modal-title">{{ editTitle }}</view>
					<view class="modal-input">
						<input 
							v-model="editValue" 
							:placeholder="editPlaceholder"
							:maxlength="editMaxlength"
							@input="onEditInput"
						/>
					</view>
					<view class="modal-buttons">
						<view class="modal-btn cancel" @click="closeEditModal">取消</view>
						<view class="modal-btn confirm" @click="confirmEdit">确定</view>
					</view>
				</view>
			</view>
		</main>

		<!-- 底部保存按钮 -->
		<view class="bottom-action">
			<button 
				class="save-btn" 
				:class="{ 'save-btn-disabled': !isFormValid || isSaving || !hasToken }"
				:disabled="!isFormValid || isSaving || !hasToken"
				@click="saveUserInfo"
			>
				<uni-icons type="save" size="20" color="#ffffff"></uni-icons>
				<text v-if="!hasToken">请先登录</text>
				<text v-else-if="isSaving">保存..</text>
				<text v-else>保存修改</text>
			</button>
			<text class="save-hint">修改信息后可能需要重新验证部分功能</text>
		</view>

		<!-- 图片选择-->
		<view class="avatar-picker" v-if="showAvatarPicker" @tap="closeAvatarPicker">
			<view class="picker-content" @tap.stop>
				<view class="picker-title">选择图片</view>
				<view class="picker-options">
					<view class="picker-option" @click="chooseImage('album')">
						<uni-icons type="image" size="24" color="#4CD964"></uni-icons>
						<text>从相册选择</text>
					</view>
				</view>
				<view class="picker-cancel" @click="closeAvatarPicker">
					<text>取消</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import BASE_URL from '../../utils/config.js'
	import { getAvatarUrl } from '../../utils/image.js'

	const DEBUG = true

	const log = (...args) => {
		if (DEBUG) console.log('[MyDetail]', ...args)
	}

	const logError = (...args) => {
		console.error('[MyDetail Error]', ...args)
	}

	export default {
		data() {
			return {
				formData: {
					id: null,
					avatar: '',
					name: '',
					username: '',
					phone: '',
					email: '',
					sex: '不展示',
					bio: '',
					birthday: '',
					account: '',
					token: '',
					role: 'USER',
					lastUsernameEditTime: ''
				},
				originalData: {},
				isSaving: false,
				showAvatarPicker: false,
				isFormValid: false,
				hasToken: false,
				isLoadingFromServer: false,
				isDataLoadedFromServer: false,
				showGenderSelector: false,
				showBirthdaySelector: false,
				showEditModal: false,
				editField: '',
				editValue: '',
				editTitle: '',
				editPlaceholder: '',
				editMaxlength: 50,
				birthdayValue: '',
				phoneCode: '',
				emailCode: '',
				phoneCountdown: 0,
				emailCountdown: 0,
				phoneTimer: null,
				emailTimer: null,
				mockPhoneCode: '',
				mockEmailCode: '',
				showPhoneCodeInput: false,
				showEmailCodeInput: false,
				nameError: '',
				originalName: '',
				nameChecking: false,
				baseUrl: BASE_URL + '/api',
				defaultAvatar: '/static/images/default-avatar.png',
				debounceTimer: null
			}
		},
		onLoad() {
			this.loadUserInfo();
		},
		onShow() {
			// 监听用户信息更新事件
			uni.$on('updateUserInfo', this.handleUserInfoUpdate);
			
			// 页面重新显示时重新加载数据（静默加载）
			if (!this.isDataLoadedFromServer && !this.isLoadingFromServer) {
				this.loadUserFromServerSilently();
			}
		},
		onPullDownRefresh() {
			this.loadUserFromServerSilently()
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 500)
		},
		onHide() {
			// 移除事件监听
			uni.$off('updateUserInfo', this.handleUserInfoUpdate);
		},
		onUnload() {
			if (this.phoneTimer) clearInterval(this.phoneTimer);
			if (this.emailTimer) clearInterval(this.emailTimer);
			if (this.debounceTimer) clearTimeout(this.debounceTimer);
		},
		computed: {
			// 性别显示文本
			genderText() {
				return this.formData.sex || '不展示';
			}
		},
		onBackPress(options) {
			// 监听返回按钮
			if (this.hasUnsavedChanges()) {
				this.showUnsavedChangesDialog();
				return true; // 阻止默认返回行为
			}
			return false;
		},
		methods: {
			// 返回上一页
			goBack() {
				if (this.hasUnsavedChanges()) {
					this.showUnsavedChangesDialog();
				} else {
					uni.navigateBack();
				}
			},
			
			// 处理用户信息更新事件
			handleUserInfoUpdate(userInfo) {
				if (userInfo) {
					this.formData = {
						...this.formData,
						...userInfo
					};
				}
			},
			
			getAvatarUrl,
			
			// 跳转到编辑页
			goToEdit(field) {
				if (field === 'username') {
					// 检查账号修改限制
					this.checkUsernameEditLimit();
					return;
				}
				switch (field) {
					case 'name':
						this.editField = 'name';
						this.editTitle = '修改名字';
						this.editPlaceholder = '请输入名字';
						this.editMaxlength = 20;
						this.editValue = this.formData.name || '';
						break;
					case 'bio':
						this.editField = 'bio';
						this.editTitle = '修改简介';
						this.editPlaceholder = '介绍喜好、个性或@你的亲友';
						this.editMaxlength = 100;
						this.editValue = this.formData.bio || '';
						break;
					case 'account':
						this.editField = 'account';
						this.editTitle = '修改账号';
						this.editPlaceholder = '设置账号';
						this.editMaxlength = 50;
						this.editValue = this.formData.account || '';
						break;
				}
				this.showEditModal = true;
			},
			
			// 检查账号修改限制
			checkUsernameEditLimit() {
				const lastEditTime = this.formData.lastUsernameEditTime;
				if (lastEditTime) {
					const lastEditDate = new Date(lastEditTime);
					const now = new Date();
					const oneYearLater = new Date(lastEditDate.getTime() + 365 * 24 * 60 * 60 * 1000);
					
					if (now < oneYearLater) {
						// 还在限制期内
						const nextEditDate = oneYearLater.toISOString().split('T')[0];
						uni.showToast({
							title: `账号一年只能修改一次，下次可修改日期：${nextEditDate}`,
							icon: 'none',
							duration: 3000
						});
						return;
					}
				}
				// 可以修改
				this.editField = 'username';
				this.editTitle = '修改账号';
				this.editPlaceholder = '请输入新账号';
				this.editMaxlength = 20;
				this.editValue = this.formData.username || '';
				this.showEditModal = true;
			},
			
			// 编辑输入处理
			onEditInput(e) {
				this.editValue = e.detail.value;
			},
			
			// 确认编辑
			confirmEdit() {
				if (this.editField === 'username' && this.editValue !== this.formData.username) {
					// 记录账号修改时间，转换为MySQL兼容的格式
					const now = new Date();
					const year = now.getFullYear();
					const month = String(now.getMonth() + 1).padStart(2, '0');
					const day = String(now.getDate()).padStart(2, '0');
					const hours = String(now.getHours()).padStart(2, '0');
					const minutes = String(now.getMinutes()).padStart(2, '0');
					const seconds = String(now.getSeconds()).padStart(2, '0');
					this.formData.lastUsernameEditTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
				}
				this.formData[this.editField] = this.editValue;
				this.closeEditModal();
			},
			
			// 关闭编辑弹窗
			closeEditModal() {
				this.showEditModal = false;
				this.editField = '';
				this.editValue = '';
				this.editTitle = '';
				this.editPlaceholder = '';
				this.editMaxlength = 50;
			},
			
			// 显示性别选择器
			showGenderPicker() {
				this.showGenderSelector = true;
			},
			
			// 选择性别
			selectGender(gender) {
				this.formData.sex = gender;
				this.closeGenderSelector();
			},
			
			// 关闭性别选择器
			closeGenderSelector() {
				this.showGenderSelector = false;
			},
			
			// 显示生日选择器
			showBirthdayPicker() {
				this.birthdayValue = this.formData.birthday || '';
				this.showBirthdaySelector = true;
			},
			
			// 生日变化
			onBirthdayChange(e) {
				this.birthdayValue = e.detail.value;
			},
			
			// 确认生日
			confirmBirthday() {
				this.formData.birthday = this.birthdayValue;
				this.closeBirthdaySelector();
			},
			
			// 关闭生日选择器
			closeBirthdaySelector() {
				this.showBirthdaySelector = false;
				this.birthdayValue = '';
			},
			
			loadUserInfo() {
				try {
					this.loadUserFromLocal();
					this.loadUserFromServerSilently();
				} catch (error) {
					logError('加载用户信息失败:', error);
					uni.showToast({ title: '加载用户信息失败', icon: 'none' });
				}
			},
			
			loadUserFromLocal() {
				const user = uni.getStorageSync('user');
				const token = uni.getStorageSync('token');
				
				log('本地用户信息:', user);
				this.hasToken = !!token;
				
				if (!user) {
					log('用户信息不存在');
					uni.showToast({ title: '请先登录', icon: 'none', duration: 2000 });
					setTimeout(() => {
						uni.switchTab({ url: '/pages/my/my' });
					}, 2000);
					return;
				}
				
				this.formData = {
					id: user.id || null,
					avatar: user.avatar || '',
					name: user.name || '',
					username: user.username || '',
					phone: user.phone || '',
					email: user.email || '',
					sex: user.sex || '不展示',
					bio: user.bio || '',
					birthday: user.birthday || '',
					account: user.account || '',
					lastUsernameEditTime: user.lastUsernameEditTime || '',
					token: user.token || '',
					role: user.role || 'USER'
				};
				
				this.originalData = JSON.parse(JSON.stringify(this.formData));
				this.originalName = user.name || '';
				this.validateForm();
			},
			
			async loadUserFromServerSilently() {
				const token = uni.getStorageSync('token');
				if (!token || this.isLoadingFromServer) return;

				this.isLoadingFromServer = true;

				try {
					const responseData = await uni.$request.get('/user/currentUser');
					this.isLoadingFromServer = false;
					
					if (!responseData || (responseData.code !== 200 && responseData.code !== '200')) {
						if (responseData?.code === 401 || responseData?.msg?.includes('Token')) {
							log('Token认证失败');
						}
						return;
					}

					const serverUser = responseData.data;
					if (!serverUser) return;

					log('服务器用户数据:', serverUser);

					const updatedData = {
						id: serverUser.id || this.formData.id,
						avatar: serverUser.avatar || this.formData.avatar,
						name: serverUser.name || this.formData.name,
						username: serverUser.username || this.formData.username,
						phone: serverUser.phone || this.formData.phone,
						email: serverUser.email || this.formData.email,
						sex: serverUser.sex || this.formData.sex || '不展示',
						bio: serverUser.bio || this.formData.bio || '',
						birthday: serverUser.birthday || this.formData.birthday || '',
						account: serverUser.account || this.formData.account || '',
						lastUsernameEditTime: serverUser.lastUsernameEditTime || this.formData.lastUsernameEditTime || '',
						token: serverUser.token || this.formData.token || token,
						role: serverUser.role || this.formData.role || 'USER'
					};

					this.formData = updatedData;
					this.isDataLoadedFromServer = true;

					const localUser = uni.getStorageSync('user') || {};
					const mergedUser = { ...localUser, ...updatedData };
					uni.setStorageSync('user', mergedUser);

					this.originalData = JSON.parse(JSON.stringify(updatedData));
					this.validateForm();

					if (this.hasDataChanged(serverUser)) {
						uni.showToast({ title: '用户信息已同步', icon: 'none', duration: 1500 });
						uni.$emit('userInfoUpdated', mergedUser);
					}
				} catch (error) {
					this.isLoadingFromServer = false;
					log('从服务器获取用户信息失败:', error);
				}
			},
			
			hasDataChanged(newUser) {
				const localUser = uni.getStorageSync('user');
				if (!localUser) return false;

				const compareFields = ['phone', 'email', 'sex', 'avatar', 'name'];
				
				for (const field of compareFields) {
					const oldValue = localUser[field] || '';
					const newValue = newUser[field] || '';
					if (oldValue !== newValue) {
						log(`字段 ${field} 变化: ${oldValue} -> ${newValue}`);
						return true;
					}
				}
				
				return false;
			},
			
			// 显示登录过期提示
			showLoginExpired() {
				uni.showModal({
					title: '提示',
					content: '登录已过期，请重新登录',
					showCancel: false,
					confirmText: '去登录',
					success: (res) => {
						if (res.confirm) {
							this.goToLogin();
						}
					}
				});
			},
			
			goToLogin() {
				log('跳转到登录页');
				
				uni.removeStorageSync('user');
				uni.removeStorageSync('token');
				this.hasToken = false;
				
				uni.reLaunch({
					url: '/pages/login/login?from=MyEdit&message=登录已过期，请重新登录'
				});
			},
			
			handleTokenExpired() {
				log('Token已过期');
				uni.showToast({
					title: '登录已过期，请重新登录',
					icon: 'none',
					duration: 2000
				});
				
				setTimeout(() => {
					this.goToLogin();
				}, 1500);
			},
			
			chooseAvatar() {
				if (!this.hasToken) {
					uni.showToast({ title: '请先登录', icon: 'none' });
					return;
				}
				this.showAvatarPicker = true;
			},
			
			closeAvatarPicker() {
				this.showAvatarPicker = false;
			},
			
			chooseImage(sourceType) {
				this.closeAvatarPicker();
				
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: [sourceType],
					success: (res) => {
						this.uploadAvatar(res.tempFilePaths[0]);
					},
					fail: (err) => {
						logError('选择图片失败:', err);
						if (!err.errMsg.includes('cancel')) {
							uni.showToast({ title: '选择图片失败', icon: 'none' });
						}
					}
				});
			},
			
			async uploadAvatar(tempFilePath) {
				uni.showLoading({ title: '上传中...', mask: true });
				
				const token = uni.getStorageSync('token');
				if (!token) {
					uni.hideLoading();
					uni.showToast({ title: '请先登录', icon: 'none' });
					return;
				}

				log('上传头像:', tempFilePath);

				uni.uploadFile({
					url: BASE_URL + `/api/user/uploadAvatar`,
					filePath: tempFilePath,
					name: 'file',
					header: { 'Authorization': `Bearer ${token}` },
					success: (uploadRes) => {
						log('上传响应:', uploadRes.statusCode);
						uni.hideLoading();
						
						if (uploadRes.statusCode !== 200) {
							logError('HTTP状态码异常:', uploadRes.statusCode);
							uni.showToast({ title: '服务器错误: ' + uploadRes.statusCode, icon: 'none' });
							return;
						}
						
						try {
							const res = JSON.parse(uploadRes.data);
							log('解析响应:', res);
							
							if (res.code === 200 || res.code === '200') {
								const avatarUrl = res.data;
								if (avatarUrl) {
									this.formData.avatar = avatarUrl;
									
									const localUser = uni.getStorageSync('user') || {};
									const updatedUser = { ...localUser, avatar: avatarUrl };
									uni.setStorageSync('user', updatedUser);
									
									uni.showToast({ title: '头像上传成功', icon: 'success', duration: 2000 });
									uni.$emit('userInfoUpdated', updatedUser);
								}
							} else {
								logError('业务错误:', res.msg);
								uni.showToast({ title: res.msg || '上传失败', icon: 'none' });
							}
						} catch (parseError) {
							logError('解析响应失败:', parseError);
							uni.showToast({ title: '解析响应失败', icon: 'none' });
						}
					},
					fail: (err) => {
						uni.hideLoading();
						logError('上传失败:', err);
						uni.showToast({ title: '上传失败: ' + (err.errMsg || '网络错误'), icon: 'none', duration: 3000 });
					}
				});
			},
			
			onPhoneInput(e) {
				let value = e.detail.value;
				this.formData.phone = value.replace(/[^\d]/g, '');
				this.validateForm();
			},
			
			validateEmail() {
				const email = this.formData.email;
				if (email && !this.isValidEmail(email)) {
					uni.showToast({ title: '请输入有效的邮箱地址', icon: 'none', duration: 2000 });
				}
				this.validateForm();
			},
			
			isValidEmail(email) {
				const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
				return emailRegex.test(email);
			},
			
			async checkName() {
				const name = this.formData.name;
				
				if (!name || name.trim() === '') {
					this.nameError = '名称不能为空';
					return false;
				}
				
				if (name === this.originalName) {
					this.nameError = '';
					return true;
				}
				
				if (name.length < 2 || name.length > 20) {
					this.nameError = '名称长度需在2-20个字符之间';
					return false;
				}
				
				this.nameChecking = true;
				
				try {
					const res = await uni.$request.post('/user/checkName', {
						name: name,
						excludeId: this.formData.id
					});
					
					log('名称检查响应', res);
					
					if (res && res.code === '200') {
						if (res.data === true) {
							this.nameError = '';
							return true;
						} else {
							this.nameError = '该名称已被使用';
							return false;
						}
					} else {
						this.nameError = res.msg || '检查名称失败';
						return false;
					}
				} catch (error) {
					logError('检查名称失败', error);
					this.nameError = '网络错误，请重试';
					return false;
				} finally {
					this.nameChecking = false;
				}
			},
			
			validateForm() {
				const { name } = this.formData;
				
				if (!name || name.trim() === '') {
					this.isFormValid = false;
					return false;
				}
				
				this.isFormValid = true;
				return true;
			},
			
			hasUnsavedChanges() {
				const current = JSON.stringify(this.formData);
				const original = JSON.stringify(this.originalData);
				const hasChanges = current !== original;
				
				log('检查未保存更改:', hasChanges);
				
				return hasChanges;
			},
			
			// 显示未保存更改对话框
			showUnsavedChangesDialog() {
				uni.showModal({
					title: '提示',
					content: '您有未保存的更改，确定要离开吗？',
					showCancel: true,
					cancelText: '继续编辑',
					confirmText: '离开',
					success: (res) => {
						if (res.confirm) {
							uni.navigateBack();
						}
					}
				});
			},
			
			async saveUserInfo() {
				if (!this.hasToken) {
					uni.showToast({ title: '请先登录', icon: 'none' });
					return;
				}
				
				if (!this.validateForm()) {
					uni.showToast({ title: '请填写正确的信息', icon: 'none' });
					return;
				}
				
				if (this.formData.name !== this.originalName) {
					const nameValid = await this.checkName();
					if (!nameValid) {
						uni.showToast({ title: this.nameError || '名称验证失败', icon: 'none' });
						return;
					}
				}
				
				if (!this.hasUnsavedChanges()) {
					uni.showToast({ title: '信息未更新', icon: 'none' });
					return;
				}
				
				this.isSaving = true;
				
				try {
					const token = uni.getStorageSync('token');
					const localUser = uni.getStorageSync('user') || {};
					
					if (!token) {
						uni.showToast({ title: '请先登录', icon: 'none' });
						this.isSaving = false;
						this.hasToken = false;
						return;
					}
					
					const requestData = {
						id: this.formData.id || localUser.id,
						username: this.formData.username || localUser.username,
						name: this.formData.name || localUser.name,
						sex: this.formData.sex || '不展示',
						bio: this.formData.bio || '',
						birthday: this.formData.birthday || '',
						account: this.formData.account || '',
						phone: this.formData.phone || localUser.phone || '',
						email: this.formData.email || localUser.email || '',
						lastUsernameEditTime: this.formData.lastUsernameEditTime || '',
						avatar: this.formData.avatar || localUser.avatar || '',
						token: this.formData.token || localUser.token || token,
						role: this.formData.role || localUser.role || 'USER'
					};
					
					Object.keys(requestData).forEach(key => {
						if (requestData[key] === undefined || requestData[key] === null) {
							requestData[key] = '';
						}
					});
					
					log('保存数据:', requestData);
					
					const response = await uni.$request.put('/user/update', requestData);
					
					log('保存响应:', response);
					
					if (response && (response.code === 200 || response.code === '200' || response.code === 'success')) {
						const updatedUser = {
							...localUser,
							name: this.formData.name || localUser.name,
							sex: this.formData.sex || '未知',
							avatar: this.formData.avatar || localUser.avatar || '',
							id: this.formData.id || localUser.id,
							token: token
						};
						
						uni.setStorageSync('user', updatedUser);
						
						this.originalData = JSON.parse(JSON.stringify(this.formData));
						this.originalName = this.formData.name;
						
						uni.showToast({ title: '保存成功', icon: 'success', duration: 2000 });
						
						uni.$emit('userInfoUpdated', updatedUser);
						
						setTimeout(() => {
							uni.navigateBack();
						}, 1500);
						
					} else if (response && (response.code === 401 || response.msg === 'Token无效或已过期')) {
						log('Token过期');
						this.handleTokenExpired();
					} else {
						uni.showToast({ title: response?.msg || '保存失败', icon: 'none' });
					}
					
				} catch (error) {
					logError('保存失败:', error);
					
					const localUser = uni.getStorageSync('user') || {};
					const updatedUser = {
						...localUser,
						name: this.formData.name || localUser.name,
						sex: this.formData.sex || '不展示',
						bio: this.formData.bio || '',
						birthday: this.formData.birthday || '',
						account: this.formData.account || '',
						phone: this.formData.phone || localUser.phone || '',
						email: this.formData.email || localUser.email || '',
						lastUsernameEditTime: this.formData.lastUsernameEditTime || '',
						avatar: this.formData.avatar || localUser.avatar || ''
					};
					
					uni.setStorageSync('user', updatedUser);
					
					this.originalData = JSON.parse(JSON.stringify(this.formData));
					
					uni.showToast({ title: '网络错误，已保存到本地', icon: 'none', duration: 2000 });
					
					uni.$emit('userInfoUpdated', updatedUser);
					
					setTimeout(() => {
						uni.navigateBack();
					}, 1500);
					
				} finally {
					this.isSaving = false;
				}
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background-color: #fafaf5;
	}

	/* 主内容区 */
	.main-content {
		padding: 0 24rpx;
		max-width: 800rpx;
		margin: 0 auto;
		padding-top: 32rpx;
	}

	/* 头像区域 */
	.avatar-section {
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 48rpx;
	}

	.avatar-wrapper {
		position: relative;
		margin-bottom: 16rpx;
	}

	.avatar-image {
		width: 128rpx;
		height: 128rpx;
		border-radius: 50%;
		border: 4rpx solid #ffffff;
		box-shadow: 0 4rpx 16rpx rgba(15, 82, 56, 0.1);
	}

	.avatar-camera {
		position: absolute;
		bottom: 0;
		right: 0;
		width: 40rpx;
		height: 40rpx;
		background-color: #0f5238;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.2);
		border: 4rpx solid #fafaf5;
	}

	.avatar-hint {
		font-size: 24rpx;
		color: #404943;
		font-weight: 500;
		text-transform: uppercase;
		letter-spacing: 2rpx;
	}

	/* 表单区域 */
	.form-section {
		background-color: #ffffff;
		border-radius: 24rpx;
		padding: 0;
		box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.02);
		margin-bottom: 32rpx;
	}

	.form-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 32rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.form-item:last-child {
		border-bottom: none;
	}

	.form-label {
		font-size: 28rpx;
		color: #333333;
		font-weight: 500;
	}

	.form-value {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.form-value text {
		font-size: 28rpx;
		color: #999999;
	}

	/* 性别选择*/
	.gender-picker {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: flex-end;
		z-index: 999;
	}

	.birthday-picker {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: flex-end;
		z-index: 999;
	}

	.picker-content {
		width: 100%;
		background-color: #ffffff;
		border-radius: 20rpx 20rpx 0 0;
		padding-bottom: env(safe-area-inset-bottom);
	}

	.picker-title {
		text-align: center;
		padding: 30rpx 0;
		font-size: 32rpx;
		color: #333333;
		font-weight: bold;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.picker-options {
		padding: 20rpx 0;
	}

	.picker-option {
		padding: 30rpx 40rpx;
		display: flex;
		align-items: center;
	}

	.picker-option text {
		font-size: 28rpx;
		color: #333333;
		margin-left: 20rpx;
	}

	.picker-option:active {
		background-color: #f5f5f5;
	}

	.picker-cancel {
		padding: 30rpx 40rpx;
		text-align: center;
		border-top: 1rpx solid #f0f0f0;
		margin-top: 10rpx;
	}

	.picker-cancel text {
		font-size: 28rpx;
		color: #666666;
	}

	.picker-cancel:active {
		background-color: #f5f5f5;
	}

	.date-picker {
		padding: 30rpx 40rpx;
	}

	.picker-buttons {
		display: flex;
		border-top: 1rpx solid #f0f0f0;
	}

	.picker-btn {
		flex: 1;
		padding: 30rpx;
		text-align: center;
		font-size: 28rpx;
	}

	.picker-btn.cancel {
		color: #666666;
		border-right: 1rpx solid #f0f0f0;
	}

	.picker-btn.confirm {
		color: #0f5238;
		font-weight: bold;
	}

	/* 编辑弹窗 */
	.edit-modal {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 999;
	}

	.modal-content {
		background-color: #ffffff;
		border-radius: 20rpx;
		width: 80%;
		max-width: 500rpx;
		padding: 30rpx;
	}

	.modal-title {
		text-align: center;
		font-size: 32rpx;
		color: #333333;
		font-weight: bold;
		margin-bottom: 30rpx;
	}

	.modal-input {
		margin-bottom: 30rpx;
	}

	.modal-input input {
		width: 100%;
		font-size: 28rpx;
		color: #333333;
		border: 1rpx solid #f0f0f0;
		border-radius: 10rpx;
		padding: 20rpx;
	}

	.modal-buttons {
		display: flex;
		gap: 20rpx;
	}

	.modal-btn {
		flex: 1;
		padding: 20rpx;
		text-align: center;
		font-size: 28rpx;
		border-radius: 10rpx;
	}

	.modal-btn.cancel {
		background-color: #f5f5f5;
		color: #666666;
	}

	.modal-btn.confirm {
		background-color: #0f5238;
		color: #ffffff;
		font-weight: bold;
	}

		/* 底部保存按钮 */
	.bottom-action {
		position: fixed;
		bottom: 0;
		left: 0;
		width: 100%;
		padding: 32rpx 24rpx;
		background: linear-gradient(to top, #fafaf5, rgba(250, 250, 245, 0.95), transparent);
		z-index: 40;
		max-width: 800rpx;
		margin: 0 auto;
		left: 50%;
		transform: translateX(-50%);
	}

	.save-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		background: linear-gradient(135deg, #0f5238, #2d6a4f);
		color: #ffffff;
		border: none;
		border-radius: 24rpx;
		padding: 24rpx;
		font-size: 28rpx;
		font-weight: bold;
		height: 88rpx;
		box-shadow: 0 4rpx 16rpx rgba(15, 82, 56, 0.2);
		transition: all 0.3s;
		width: 100%;
		font-family: 'Plus Jakarta Sans', sans-serif;
	}

	.save-btn:active:not(.save-btn-disabled) {
		transform: scale(0.98);
		box-shadow: 0 2rpx 8rpx rgba(15, 82, 56, 0.2);
	}

	.save-btn-disabled {
		background: #cccccc !important;
		opacity: 0.7;
	}

	.save-hint {
		display: block;
		text-align: center;
		font-size: 20rpx;
		color: #707973;
		margin-top: 16rpx;
		text-transform: uppercase;
		letter-spacing: 2rpx;
	}

	/* 头像选择*/
	.avatar-picker {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: flex-end;
		z-index: 999;
	}

	.picker-content {
		width: 100%;
		background-color: #ffffff;
		border-radius: 20rpx 20rpx 0 0;
		padding-bottom: env(safe-area-inset-bottom);
	}

	.picker-title {
		text-align: center;
		padding: 30rpx 0;
		font-size: 32rpx;
		color: #333333;
		font-weight: bold;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.picker-options {
		padding: 20rpx 0;
	}

	.picker-option {
		padding: 30rpx 40rpx;
		display: flex;
		align-items: center;
	}

	.picker-option text {
		font-size: 28rpx;
		color: #333333;
		margin-left: 20rpx;
	}

	.picker-option:active {
		background-color: #f5f5f5;
	}

	.picker-cancel {
		padding: 30rpx 40rpx;
		text-align: center;
		border-top: 1rpx solid #f0f0f0;
		margin-top: 10rpx;
	}

	.picker-cancel text {
		font-size: 28rpx;
		color: #666666;
	}

	.picker-cancel:active {
		background-color: #f5f5f5;
	}
</style>