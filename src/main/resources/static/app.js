// ==================== 全局状态 ====================
let currentUser = null;
let currentSession = null;
let timerInterval = null;

// ==================== 工具函数 ====================

const getApiUrl = (path) => `/api/v1${path}`;

const postJson = async (url, data) => {
  const response = await fetch(getApiUrl(url), {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  });
  
  if (!response.ok) {
    throw new Error(`HTTP ${response.status}: ${response.statusText}`);
  }
  
  return response.json();
};

const getJson = async (url) => {
  const response = await fetch(getApiUrl(url));
  
  if (!response.ok) {
    throw new Error(`HTTP ${response.status}: ${response.statusText}`);
  }
  
  return response.json();
};

const showMessage = (text, type = 'info') => {
  const box = document.getElementById('messageBox');
  const textEl = document.getElementById('messageText');
  
  textEl.textContent = text;
  box.className = `message-box show ${type}`;
  
  setTimeout(() => {
    box.classList.remove('show');
  }, 3000);
};

const showLoading = () => {
  document.getElementById('loadingOverlay').style.display = 'flex';
};

const hideLoading = () => {
  document.getElementById('loadingOverlay').style.display = 'none';
};

// ==================== 认证功能 ====================

// 初始化登录页面
const initAuthPage = async () => {
  try {
    // 加载快速登录用户列表
    const students = await getJson('/auth/students');
    const quickUsersEl = document.getElementById('quickUsers');
    
    quickUsersEl.innerHTML = students.map(student => `
      <div class="quick-user-card" onclick="quickLogin('${student.username}', '123456')">
        <div class="quick-user-avatar">👤</div>
        <div class="quick-user-name">${student.realName || student.username}</div>
      </div>
    `).join('');
  } catch (error) {
    console.error('加载用户列表失败:', error);
  }
};

// 快速登录
const quickLogin = (username, password) => {
  document.getElementById('loginUsername').value = username;
  document.getElementById('loginPassword').value = password;
  login();
};

// 登录
const login = async () => {
  const username = document.getElementById('loginUsername').value.trim();
  const password = document.getElementById('loginPassword').value;
  
  if (!username || !password) {
    showMessage('请输入用户名和密码', 'error');
    return;
  }
  
  try {
    showLoading();
    
    const result = await postJson('/auth/login', { username, password });
    
    if (result.success) {
      currentUser = result.user;
      localStorage.setItem('currentUser', JSON.stringify(currentUser));
      
      showMessage('✅ 登录成功！');
      switchToApp();
      initSession();
    } else {
      showMessage(result.message || '登录失败', 'error');
    }
  } catch (error) {
    showMessage('登录失败: ' + error.message, 'error');
  } finally {
    hideLoading();
  }
};

// 注册
const register = async () => {
  const username = document.getElementById('regUsername').value.trim();
  const password = document.getElementById('regPassword').value;
  const realName = document.getElementById('regRealName').value.trim();
  
  if (!username || username.length < 3) {
    showMessage('用户名至少3个字符', 'error');
    return;
  }
  
  if (!password || password.length < 6) {
    showMessage('密码至少6位', 'error');
    return;
  }
  
  if (!realName || realName.length < 2) {
    showMessage('请输入真实姓名（至少2个字符）', 'error');
    return;
  }
  
  // 安全检查：确保真实姓名不等于密码
  if (realName === password) {
    showMessage('真实姓名不能与密码相同', 'error');
    return;
  }
  
  try {
    showLoading();
    
    const result = await postJson('/auth/register', { username, password, realName });
    
    if (result.success) {
      showMessage('✅ 注册成功！请登录');
      showLoginForm();
    } else {
      showMessage(result.message || '注册失败', 'error');
    }
  } catch (error) {
    showMessage('注册失败: ' + error.message, 'error');
  } finally {
    hideLoading();
  }
};

// 显示登录表单
const showLoginForm = () => {
  document.getElementById('loginForm').style.display = 'block';
  document.getElementById('registerForm').style.display = 'none';
};

// 显示注册表单
const showRegisterForm = () => {
  document.getElementById('loginForm').style.display = 'none';
  document.getElementById('registerForm').style.display = 'block';
};

// 退出登录
const logout = () => {
  currentUser = null;
  currentSession = null;
  localStorage.removeItem('currentUser');
  
  if (timerInterval) {
    clearInterval(timerInterval);
  }
  
  document.getElementById('authPage').classList.add('active');
  document.getElementById('appPage').classList.remove('active');
  
  showMessage('已退出登录');
};

// 切换到应用页面
const switchToApp = () => {
  document.getElementById('authPage').classList.remove('active');
  document.getElementById('appPage').classList.add('active');
  
  // 更新用户信息 - 优先显示真实姓名，如果没有则显示用户名
  const displayName = currentUser.realName && currentUser.realName !== currentUser.passwordHash 
    ? currentUser.realName 
    : currentUser.username;
  document.getElementById('userName').textContent = displayName;
};

// ==================== 会话管理 ====================

// 初始化会话
const initSession = async () => {
  try {
    showLoading();
    
    // 获取题目信息（这里简化处理，直接使用第一个题目）
    const problem = {
      id: 1,
      title: '构建一个简单的待办事项列表',
      description: '请实现一个待办事项列表应用，要求：\n\n1. 能够添加任务（标题不能为空，不能重复）\n2. 能够删除任务\n3. 能够标记任务完成/未完成\n4. 能够查看所有任务或按状态筛选\n5. 能够清空所有任务\n\n要求使用 JavaScript 实现，代码要有良好的注释和命名规范。',
      difficulty: 'Easy',
      language: 'JavaScript'
    };
    
    displayProblem(problem);
    
    // 创建会话
    const sessionData = await postJson('/sessions', {
      userId: currentUser.id,
      problemId: problem.id
    });
    
    currentSession = sessionData;
    startTimer();
    
    showMessage('✅ 会话已创建，开始编码吧！');
  } catch (error) {
    showMessage('创建会话失败: ' + error.message, 'error');
  } finally {
    hideLoading();
  }
};

// 显示题目
const displayProblem = (problem) => {
  document.getElementById('problemTitle').textContent = problem.title;
  document.getElementById('problemDescription').innerHTML = problem.description.replace(/\n/g, '<br>');
  document.getElementById('difficultyBadge').textContent = 
    problem.difficulty === 'Easy' ? '简单' : 
    problem.difficulty === 'Medium' ? '中等' : '困难';
  document.getElementById('problemLanguage').textContent = problem.language;
};

// 计时器
const startTimer = () => {
  const timerElement = document.getElementById('timer');
  let seconds = 0;
  
  timerInterval = setInterval(() => {
    seconds++;
    const mins = Math.floor(seconds / 60).toString().padStart(2, '0');
    const secs = (seconds % 60).toString().padStart(2, '0');
    timerElement.textContent = `${mins}:${secs}`;
  }, 1000);
};

// ==================== 代码编辑 ====================

// 保存代码快照
const saveCodeSnapshot = async () => {
  if (!currentSession) {
    showMessage('请先开始会话', 'error');
    return;
  }
  
  const code = document.getElementById('codeEditor').value;
  const filePath = document.getElementById('filePath').value;
  
  // 获取光标位置
  const textarea = document.getElementById('codeEditor');
  const cursorPos = getCursorPosition(textarea);
  
  // 显示临时保存状态
  const statusEl = document.getElementById('autoSaveStatus');
  statusEl.textContent = '💾 保存中...';
  statusEl.style.color = '#ed8936';
  
  try {
    const result = await postJson('/snapshots', {
      sessionId: currentSession.sessionId || currentSession.id,
      filePath: filePath,
      content: code,
      cursorLine: cursorPos.line,
      cursorColumn: cursorPos.column
    });
    
    statusEl.textContent = '✅ 已保存 ' + new Date().toLocaleTimeString();
    statusEl.style.color = '#48bb78';
    showMessage('💾 代码已保存');
    
    setTimeout(() => {
      statusEl.textContent = '自动保存已开启';
      statusEl.style.color = '#718096';
    }, 3000);
    
  } catch (error) {
    statusEl.textContent = '❌ 保存失败';
    statusEl.style.color = '#f56565';
    showMessage('保存失败: ' + error.message, 'error');
  }
};

// 获取光标位置
const getCursorPosition = (textarea) => {
  const text = textarea.value.substring(0, textarea.selectionStart);
  const lines = text.split('\n');
  return {
    line: lines.length,
    column: lines[lines.length - 1].length + 1
  };
};

// 更新光标位置显示
const updateCursorPos = () => {
  const textarea = document.getElementById('codeEditor');
  const pos = getCursorPosition(textarea);
  document.getElementById('cursorPos').textContent = `行 ${pos.line}, 列 ${pos.column}`;
};

// ==================== 评估功能 ====================

// 实时评估
const realtimeEvaluation = async () => {
  if (!currentSession) {
    showMessage('请先开始会话', 'error');
    return;
  }
  
  try {
    showLoading();
    document.querySelector('.loading-overlay p').textContent = '正在分析代码，请稍候...';
    
    const timeoutMsg = setTimeout(() => {
      document.querySelector('.loading-overlay p').textContent = 'AI 分析中，可能需要 10-30 秒...';
    }, 5000);
    
    const result = await postJson('/evaluation/realtime', {
      sessionId: currentSession.sessionId || currentSession.id
    });
    
    clearTimeout(timeoutMsg);
    displayEvalResult(result);
  } catch (error) {
    showMessage('评估失败: ' + error.message, 'error');
  } finally {
    hideLoading();
    document.querySelector('.loading-overlay p').textContent = '处理中...';
  }
};

// 提交最终评估
const submitFinalEvaluation = async () => {
  if (!currentSession) {
    showMessage('请先开始会话', 'error');
    return;
  }
  
  if (!confirm('确定要提交最终评估吗？提交后将无法再次修改。')) {
    return;
  }
  
  try {
    showLoading();
    document.querySelector('.loading-overlay p').textContent = '正在生成最终报告...';
    
    const timeoutMsg = setTimeout(() => {
      document.querySelector('.loading-overlay p').textContent = 'AI 深度分析中，可能需要 15-30 秒...';
    }, 5000);
    
    const result = await postJson('/evaluation/final', {
      sessionId: currentSession.sessionId || currentSession.id
    });
    
    clearTimeout(timeoutMsg);
    displayEvalResult(result);
    showMessage('✅ 评估已完成！');
    
    if (timerInterval) {
      clearInterval(timerInterval);
    }
  } catch (error) {
    showMessage('提交失败: ' + error.message, 'error');
  } finally {
    hideLoading();
    document.querySelector('.loading-overlay p').textContent = '处理中...';
  }
};

// 显示评估结果
const displayEvalResult = (result) => {
  const evalPanel = document.getElementById('evalPanel');
  const totalScore = document.getElementById('totalScore');
  const dimensionScores = document.getElementById('dimensionScores');
  const dimensionFeedbackList = document.getElementById('dimensionFeedbackList');
  const feedbackContent = document.getElementById('feedbackContent');
  const problemsList = document.getElementById('problemsList');
  
  // 显示总分
  const score = result.currentScore || result.totalScore || 0;
  totalScore.textContent = score.toFixed(1);
  
  // 设置颜色
  if (score >= 90) {
    totalScore.style.background = 'linear-gradient(135deg, #48bb78 0%, #38a169 100%)';
  } else if (score >= 70) {
    totalScore.style.background = 'linear-gradient(135deg, #4299e1 0%, #3182ce 100%)';
  } else if (score >= 60) {
    totalScore.style.background = 'linear-gradient(135deg, #ed8936 0%, #dd6b20 100%)';
  } else {
    totalScore.style.background = 'linear-gradient(135deg, #fc8181 0%, #f56565 100%)';
  }
  
  // 显示维度分数和详细意见
  if (result.dimensionScores && result.dimensionScores.length > 0) {
    dimensionScores.innerHTML = result.dimensionScores.map(dim => `
      <div class="dimension-item">
        <div class="dimension-info">
          <span class="dimension-name">${dim.name || dim.code}</span>
          <span class="dimension-score">${dim.score.toFixed(1)}</span>
        </div>
        <div class="dimension-bar">
          <div class="dimension-fill" style="width: ${dim.score}%"></div>
        </div>
      </div>
    `).join('');
    
    // 显示各维度详细反馈
    dimensionFeedbackList.innerHTML = result.dimensionScores.map(dim => `
      <div class="dimension-feedback-item">
        <div class="dimension-feedback-header">
          <strong>${dim.name || dim.code}</strong>
          <span class="dimension-feedback-score">${dim.score.toFixed(1)}分</span>
        </div>
        ${dim.comment ? `<div class="dimension-feedback-comment">${dim.comment}</div>` : ''}
      </div>
    `).join('');
  }
  
  // 显示总体反馈（中文）
  if (result.feedbackSummary) {
    feedbackContent.innerHTML = `<pre>${result.feedbackSummary}</pre>`;
  } else {
    feedbackContent.innerHTML = '<p>暂无总体反馈</p>';
  }
  
  // 显示问题
  const problems = result.latestProblems || result.problems || [];
  if (problems.length > 0) {
    problemsList.innerHTML = problems.map(problem => `
      <div class="problem-item">
        <div class="problem-header">
          <span class="problem-file">${problem.file || problem.filePath || '未知文件'}</span>
          <span class="problem-severity ${(problem.severity || 'general').toLowerCase()}">
            ${problem.severity || '一般'}
          </span>
        </div>
        <div class="problem-message">${problem.message || problem.description}</div>
        ${problem.suggestion ? `<div class="problem-suggestion">💡 ${problem.suggestion}</div>` : ''}
      </div>
    `).join('');
  } else {
    problemsList.innerHTML = '<p class="no-problems">✅ 未发现明显问题，做得很好！</p>';
  }
  
  // 显示面板
  evalPanel.style.display = 'block';
  evalPanel.scrollIntoView({ behavior: 'smooth' });
};

// 关闭评估面板
const closeEvalPanel = () => {
  document.getElementById('evalPanel').style.display = 'none';
};

// ==================== 历史快照 ====================

// 查看历史快照
const viewSnapshots = async () => {
  if (!currentSession) {
    showMessage('请先开始会话', 'error');
    return;
  }
  
  try {
    showLoading();
    
    const snapshots = await getJson(`/snapshots/session/${currentSession.sessionId || currentSession.id}`);
    
    const snapshotList = document.getElementById('snapshotList');
    
    if (snapshots.length === 0) {
      snapshotList.innerHTML = '<p class="empty-state">还没有保存过代码快照</p>';
    } else {
      snapshotList.innerHTML = snapshots.map((snap, index) => `
        <div class="snapshot-item">
          <div class="snapshot-index">#${index + 1}</div>
          <div class="snapshot-info">
            <div class="snapshot-time">${new Date(snap.timestamp).toLocaleString('zh-CN')}</div>
            <div class="snapshot-id">ID: ${snap.snapshotId}</div>
          </div>
        </div>
      `).join('');
    }
    
    document.getElementById('snapshotModal').style.display = 'flex';
  } catch (error) {
    showMessage('加载快照失败: ' + error.message, 'error');
  } finally {
    hideLoading();
  }
};

// 关闭快照弹窗
const closeSnapshotModal = () => {
  document.getElementById('snapshotModal').style.display = 'none';
};

// ==================== 历史记录 ====================

// 加载历史记录
const loadHistory = async () => {
  if (!currentUser) {
    showMessage('请先登录', 'error');
    return;
  }
  
  try {
    showLoading();
    
    const history = await getJson(`/evaluation/history?userId=${currentUser.id}&page=0&size=10`);
    
    const historyContent = document.getElementById('historyContent');
    
    if (!history.records || history.records.length === 0) {
      historyContent.innerHTML = '<p class="empty-state">暂无历史记录</p>';
      return;
    }
    
    historyContent.innerHTML = `
      <div class="history-list">
        ${history.records.map(record => `
          <div class="history-item" onclick="viewReportDetail(${record.reportId})">
            <div class="history-score">${record.totalScore.toFixed(1)}</div>
            <div class="history-info">
              <div class="history-time">${new Date(record.createdAt).toLocaleString('zh-CN')}</div>
              <div class="history-session">会话 #${record.sessionId}</div>
            </div>
            <div class="history-action">查看详情 →</div>
          </div>
        `).join('')}
      </div>
    `;
  } catch (error) {
    showMessage('加载历史失败: ' + error.message, 'error');
  } finally {
    hideLoading();
  }
};

// 查看报告详情
const viewReportDetail = async (reportId) => {
  try {
    showLoading();
    
    const report = await getJson(`/evaluation/report/${reportId}`);
    
    const detailContent = document.getElementById('reportDetailContent');
    
    detailContent.innerHTML = `
      <div class="report-detail">
        <div class="report-header">
          <h3>评估报告 #${report.reportId}</h3>
          <div class="report-total-score">${report.totalScore.toFixed(1)}分</div>
        </div>
        
        <div class="report-dimensions">
          ${(report.dimensions || []).map(dim => `
            <div class="report-dimension">
              <strong>${dim.name || dim.code}</strong>: ${dim.score.toFixed(1)}分
              ${dim.comment ? `<br><small>${dim.comment}</small>` : ''}
            </div>
          `).join('')}
        </div>
        
        <div class="report-feedback">
          <h4>总体评价</h4>
          <pre>${report.feedbackSummary || '暂无反馈'}</pre>
        </div>
        
        <div class="report-problems">
          <h4>发现的问题</h4>
          ${(report.problems || []).length > 0 ? 
            report.problems.map(p => `<div class="problem-brief">${p.message}</div>`).join('') :
            '<p>✅ 未发现问题</p>'
          }
        </div>
      </div>
    `;
    
    document.getElementById('reportDetailModal').style.display = 'flex';
  } catch (error) {
    showMessage('加载报告失败: ' + error.message, 'error');
  } finally {
    hideLoading();
  }
};

// 关闭报告详情弹窗
const closeReportModal = () => {
  document.getElementById('reportDetailModal').style.display = 'none';
};

// ==================== 初始化 ====================

document.addEventListener('DOMContentLoaded', () => {
  // 检查是否已登录
  const savedUser = localStorage.getItem('currentUser');
  if (savedUser) {
    currentUser = JSON.parse(savedUser);
    switchToApp();
    initSession();
  } else {
    initAuthPage();
  }
  
  // 登录/注册事件
  document.getElementById('loginBtn').addEventListener('click', login);
  document.getElementById('registerBtn').addEventListener('click', register);
  document.getElementById('showRegister').addEventListener('click', (e) => {
    e.preventDefault();
    showRegisterForm();
  });
  document.getElementById('showLogin').addEventListener('click', (e) => {
    e.preventDefault();
    showLoginForm();
  });
  
  // 退出登录
  document.getElementById('logoutBtn').addEventListener('click', logout);
  
  // 编辑器事件
  document.getElementById('codeEditor').addEventListener('input', updateCursorPos);
  document.getElementById('codeEditor').addEventListener('click', updateCursorPos);
  document.getElementById('codeEditor').addEventListener('keyup', updateCursorPos);
  
  // Ctrl+S 保存
  document.getElementById('codeEditor').addEventListener('keydown', (e) => {
    if (e.ctrlKey && e.key === 's') {
      e.preventDefault();
      saveCodeSnapshot();
    }
  });
  
  // 按钮事件
  document.getElementById('saveSnapshot').addEventListener('click', saveCodeSnapshot);
  document.getElementById('viewSnapshots').addEventListener('click', viewSnapshots);
  document.getElementById('realtimeEval').addEventListener('click', realtimeEvaluation);
  document.getElementById('submitFinal').addEventListener('click', submitFinalEvaluation);
  document.getElementById('closeEval').addEventListener('click', closeEvalPanel);
  
  // 弹窗关闭
  document.getElementById('closeSnapshotModal').addEventListener('click', closeSnapshotModal);
  document.getElementById('closeReportModal').addEventListener('click', closeReportModal);
  
  // 点击弹窗外部关闭
  document.getElementById('snapshotModal').addEventListener('click', (e) => {
    if (e.target.id === 'snapshotModal') closeSnapshotModal();
  });
  document.getElementById('reportDetailModal').addEventListener('click', (e) => {
    if (e.target.id === 'reportDetailModal') closeReportModal();
  });
});
