(function () {
  const e = React.createElement;
  const { useState } = React;

  const rootEl = document.getElementById('login-root');
  const csrfToken = rootEl?.getAttribute('data-csrf') || '';
  const initialStatus = rootEl?.getAttribute('data-error') === 'true'
    ? 'Nieprawidłowy adres e-mail lub hasło.'
    : rootEl?.getAttribute('data-logout') === 'true'
      ? 'Wylogowano pomyślnie.'
      : rootEl?.getAttribute('data-expired') === 'true'
        ? 'Sesja wygasła. Zaloguj się ponownie.'
        : '';

  function LoginForm() {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [remember, setRemember] = useState(false);
    const [status, setStatus] = useState(initialStatus);

    function handleSubmit(event) {
      // Native POST lets Spring Security create the session and redirect.
      // The hidden CSRF field is appended by the form below.
      return true;
    }

    return e(
      'div',
      null,
      e(
        'div',
        { className: 'card-header' },
        e('span', { className: 'label' }, 'Witaj ponownie'),
        e('h2', null, 'Zaloguj się'),
        e('p', null, 'Wpisz swoje dane, aby przejść do panelu klienta.')
      ),
      e(
        'form',
        { action: '/login', method: 'post', onSubmit: handleSubmit },
        e('input', { type: 'hidden', name: '_csrf', value: csrfToken }),
        e(
          'div',
          { className: 'field' },
          e('label', { htmlFor: 'email' }, 'Adres e-mail'),
          e('input', {
            id: 'email',
            name: 'email',
            type: 'email',
            autoComplete: 'email',
            placeholder: 'np. anna@beautysaloon.pl',
            value: email,
            onChange: function (ev) { setEmail(ev.target.value); },
            required: true
          })
        ),
        e(
          'div',
          { className: 'field' },
          e('label', { htmlFor: 'password' }, 'Hasło'),
          e('input', {
            id: 'password',
            name: 'password',
            type: 'password',
            autoComplete: 'current-password',
            placeholder: 'Wpisz hasło',
            value: password,
            onChange: function (ev) { setPassword(ev.target.value); },
            required: true
          })
        ),
        e(
          'div',
          { className: 'form-row' },
          e(
            'label',
            { className: 'remember' },
            e('input', {
              type: 'checkbox',
              name: 'remember',
              value: 'on',
              checked: remember,
              onChange: function (ev) { setRemember(ev.target.checked); }
            }),
            e('span', null, 'Zapamiętaj mnie')
          ),
          e('a', { className: 'muted-link', href: '#', onClick: function (ev) { ev.preventDefault(); } }, 'Nie pamiętasz hasła?')
        ),
        e('button', { type: 'submit', className: 'submit-btn' }, 'Zaloguj się')
      ),
      e(
        'p',
        { className: 'footer-note', style: { marginTop: '20px' } },
        'Nie masz konta? ',
        e('a', { className: 'muted-link', href: '#', onClick: function (ev) { ev.preventDefault(); } }, 'Skontaktuj się z salonem')
      ),
      status ? e('div', { className: 'status visible', role: 'status', 'aria-live': 'polite' }, status) : null
    );
  }

  if (rootEl) {
    const root = ReactDOM.createRoot(rootEl);
    root.render(e(LoginForm));
  }
})();
