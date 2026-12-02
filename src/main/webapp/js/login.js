const form = document.getElementById('loginForm');
const usernameInput = document.getElementById('username');
const passwordInput = document.getElementById('password');
const errorBox = document.getElementById('loginError');
const button = document.getElementById('loginButton');

document.querySelector('.password-toggle').addEventListener('click', () => {
    const visible = passwordInput.type === 'text';
    passwordInput.type = visible ? 'password' : 'text';
    document.querySelector('.password-toggle').classList.toggle('is-active', !visible);
});

document.querySelectorAll('.demo-grid button').forEach((item) => {
    item.addEventListener('click', () => {
        usernameInput.value = item.dataset.user;
        passwordInput.value = '123456';
        errorBox.hidden = true;
        passwordInput.focus();
    });
});

form.addEventListener('submit', async (event) => {
    event.preventDefault();
    const username = usernameInput.value.trim();
    const password = passwordInput.value;
    errorBox.hidden = true;
    if (!username || !password) {
        showError('请输入账号和密码');
        return;
    }
    button.disabled = true;
    button.classList.add('is-loading');
    button.querySelector('span').textContent = '正在登录';
    try {
        const result = await api('/auth/login', {
            method: 'POST',
            body: JSON.stringify({username, password})
        });
        setToken(result.token);
        localStorage.setItem('club_session', JSON.stringify({
            user: result.user,
            roles: result.roles,
            permissions: result.permissions,
            menus: result.menus
        }));
        location.replace('app.html#/dashboard');
    } catch (error) {
        showError(error.message);
        button.disabled = false;
        button.classList.remove('is-loading');
        button.querySelector('span').textContent = '登录系统';
    }
});

function showError(message) {
    errorBox.textContent = message;
    errorBox.hidden = false;
    errorBox.classList.remove('shake');
    void errorBox.offsetWidth;
    errorBox.classList.add('shake');
}
