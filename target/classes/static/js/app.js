document.addEventListener('DOMContentLoaded', () => {
    // === DOM ELEMENTS ===
    const loginScreen = document.getElementById('login-screen');
    const chatDashboard = document.getElementById('chat-dashboard');
    const loginForm = document.getElementById('login-form');
    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    const btnLoginSubmit = document.getElementById('btn-login-submit');
    const loginBtnText = document.getElementById('login-btn-text');
    const loginBtnSpinner = document.getElementById('login-btn-spinner');
    
    const chatMessagesContainer = document.getElementById('chat-messages-container');
    const chatInputForm = document.getElementById('chat-input-form');
    const chatMessageInput = document.getElementById('chat-message-input');
    const btnLogout = document.getElementById('btn-logout');
    
    // User Profile Header
    const userDisplayName = document.getElementById('user-display-name');
    const userInitial = document.getElementById('user-initial');
    
    // NLP Live Variable Inspector
    const nlpVarName = document.getElementById('nlp-var-name');
    const nlpVarSentiment = document.getElementById('nlp-var-sentiment');
    const nlpVarIntent = document.getElementById('nlp-var-intent');
    const nlpVarConfidence = document.getElementById('nlp-var-confidence');
    
    // Demo Credentials Badges
    const demoBadges = document.querySelectorAll('.demo-badge');
    
    // Suggested Prompts
    const suggestedPromptButtons = document.querySelectorAll('.suggested-prompt-btn');

    let currentUser = null;
    let currentDisplayName = null;
    let currentToken = null;

    // === 1. TOAST NOTIFICATION FUNCTION ===
    function showToast(message, type = 'success', duration = 3500) {
        const toastContainer = document.getElementById('toast-container');
        if (!toastContainer) return;

        const toast = document.createElement('div');
        toast.className = `toast max-w-sm px-4 py-3 rounded-xl shadow-lg border text-sm font-medium flex items-center gap-2 pointer-events-auto animate-fade-in-up`;
        
        let icon = 'info';
        if (type === 'success') {
            toast.classList.add('toast-success');
            icon = 'check_circle';
        } else if (type === 'error') {
            toast.classList.add('toast-error');
            icon = 'error';
        } else {
            toast.classList.add('toast-info');
            icon = 'info';
        }

        toast.innerHTML = `
            <span class="material-symbols-outlined text-[20px]">${icon}</span>
            <span>${message}</span>
        `;

        toastContainer.appendChild(toast);

        // Slide out and remove toast
        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateY(-10px)';
            toast.style.transition = 'all 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, duration);
    }

    // === 2. AUTHENTICATION & LOGIN PROCESS ===
    
    // Pre-fill demo badges
    demoBadges.forEach(badge => {
        badge.addEventListener('click', (e) => {
            e.preventDefault();
            const user = badge.getAttribute('data-user');
            const pass = badge.getAttribute('data-pass');
            usernameInput.value = user;
            passwordInput.value = pass;
            showToast(`Filled credentials for ${user}`, 'info', 1500);
        });
    });

    // Handle Login Form Submit
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const username = usernameInput.value.trim();
        const password = passwordInput.value;

        // Set Loading State
        loginBtnText.textContent = 'Authenticating...';
        loginBtnSpinner.classList.remove('hidden');
        btnLoginSubmit.disabled = true;

        try {
            const response = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            const data = await response.json();

            if (response.ok && data.success) {
                // Store session variables
                localStorage.setItem('nexus_token', data.token);
                localStorage.setItem('nexus_displayName', data.displayName);
                localStorage.setItem('nexus_username', username);
                
                showToast(`Welcome back, ${data.displayName}!`, 'success');
                
                // Transition screens
                loginSuccess(data.displayName, username);
            } else {
                showToast(data.message || 'Authentication failed. Please check credentials.', 'error');
                resetLoginState();
            }
        } catch (error) {
            console.error('Login error:', error);
            showToast('Unable to connect to Server. Ensure Spring Boot is running.', 'error');
            resetLoginState();
        }
    });

    function resetLoginState() {
        loginBtnText.textContent = 'Authenticate';
        loginBtnSpinner.classList.add('hidden');
        btnLoginSubmit.disabled = false;
        passwordInput.value = '';
    }

    function loginSuccess(displayName, username, isFirstTime = true) {
        currentUser = username;
        currentDisplayName = displayName;
        currentToken = localStorage.getItem('nexus_token');

        // Set profile details
        userDisplayName.textContent = displayName;
        userInitial.textContent = displayName.charAt(0).toUpperCase();

        // Screen animations transition
        loginScreen.classList.remove('scale-100', 'opacity-100');
        loginScreen.classList.add('scale-95', 'opacity-0');
        
        setTimeout(() => {
            loginScreen.classList.add('hidden');
            chatDashboard.classList.remove('hidden');
            
            // Trigger layout reflow for animation
            void chatDashboard.offsetWidth;
            
            chatDashboard.classList.remove('translate-y-12', 'opacity-0');
            chatDashboard.classList.add('translate-y-0', 'opacity-100');
            
            // Initialize Chat Workspace
            initChat();
        }, 300);
    }

    // Logout Process
    btnLogout.addEventListener('click', () => {
        localStorage.removeItem('nexus_token');
        localStorage.removeItem('nexus_displayName');
        localStorage.removeItem('nexus_username');

        chatDashboard.classList.remove('translate-y-0', 'opacity-100');
        chatDashboard.classList.add('translate-y-12', 'opacity-0');
        
        setTimeout(() => {
            chatDashboard.classList.add('hidden');
            loginScreen.classList.remove('hidden');
            
            void loginScreen.offsetWidth;
            
            loginScreen.classList.remove('scale-95', 'opacity-0');
            loginScreen.classList.add('scale-100', 'opacity-100');
            
            resetLoginState();
            chatMessagesContainer.innerHTML = '';
            
            // Clear inspector
            nlpVarName.textContent = '—';
            nlpVarSentiment.innerHTML = '<span class="w-1.5 h-1.5 rounded-full bg-slate-500"></span> Neutral';
            nlpVarIntent.textContent = '—';
            nlpVarConfidence.textContent = '—';
            
            showToast('Successfully logged out.', 'info');
        }, 300);
    });

    // Check existing authentication state on load
    const savedToken = localStorage.getItem('nexus_token');
    const savedDisplayName = localStorage.getItem('nexus_displayName');
    const savedUsername = localStorage.getItem('nexus_username');

    if (savedToken && savedDisplayName && savedUsername) {
        loginSuccess(savedDisplayName, savedUsername, false);
    }

    // === 3. CHAT LOGIC AND RENDERING ===

    async function initChat() {
        chatMessagesContainer.innerHTML = '';
        const sessionId = `session-${currentUser}`;
        
        // 1. Fetch History from H2 Database
        showToast('Syncing chat history...', 'info', 1500);
        try {
            const historyResponse = await fetch(`/api/chat/history?sessionId=${sessionId}`);
            if (historyResponse.ok) {
                const logs = await historyResponse.json();
                if (logs && logs.length > 0) {
                    logs.forEach(log => {
                        appendMessageBubble('user', log.userMessage);
                        appendMessageBubble('bot', log.botResponse);
                    });
                } else {
                    // Send initial greeting if history is empty
                    sendGreeting();
                }
            } else {
                sendGreeting();
            }
        } catch (error) {
            console.error('Error fetching chat history:', error);
            sendGreeting(); // Fallback to greeting if fetch fails
        }

        // 2. Fetch Session Context variables to initialize inspector
        try {
            const contextResponse = await fetch(`/api/chat/context?sessionId=${sessionId}`);
            if (contextResponse.ok) {
                const variables = await contextResponse.json();
                updateNLPInspector(variables, 'None', 0.0);
            }
        } catch (error) {
            console.error('Error fetching session context:', error);
        }
        
        scrollMessagesToBottom();
    }

    function sendGreeting() {
        appendMessageBubble('bot', `Hello ${currentDisplayName}! I am Nexus, your intelligent conversational assistant. I support both precise phrase matches and tokenized NLP intents. Go ahead and type a message below, or try out one of the suggested prompts in the sidebar!`);
        scrollMessagesToBottom();
    }

    // Append Chat Bubble HTML
    function appendMessageBubble(sender, text) {
        const bubble = document.createElement('div');
        bubble.className = `flex ${sender === 'user' ? 'justify-end' : 'justify-start'} animate-fade-in-up`;
        
        const contentClass = sender === 'user' ? 'chat-bubble-user' : 'chat-bubble-bot';
        
        bubble.innerHTML = `
            <div class="max-w-[70%] px-4 py-3 rounded-2xl text-sm leading-relaxed ${contentClass} break-words">
                ${escapeHTML(text)}
            </div>
        `;
        chatMessagesContainer.appendChild(bubble);
    }

    // Renders typing animation
    let typingIndicatorNode = null;
    function showTypingIndicator() {
        if (typingIndicatorNode) return;
        
        typingIndicatorNode = document.createElement('div');
        typingIndicatorNode.className = `flex justify-start animate-fade-in-up`;
        typingIndicatorNode.innerHTML = `
            <div class="px-5 py-3.5 chat-bubble-bot flex items-center gap-1">
                <span class="w-1.5 h-1.5 bg-slate-400 rounded-full animate-bounce" style="animation-delay: 0s"></span>
                <span class="w-1.5 h-1.5 bg-slate-400 rounded-full animate-bounce" style="animation-delay: 0.15s"></span>
                <span class="w-1.5 h-1.5 bg-slate-400 rounded-full animate-bounce" style="animation-delay: 0.3s"></span>
            </div>
        `;
        chatMessagesContainer.appendChild(typingIndicatorNode);
        scrollMessagesToBottom();
    }

    function removeTypingIndicator() {
        if (typingIndicatorNode) {
            typingIndicatorNode.remove();
            typingIndicatorNode = null;
        }
    }

    function scrollMessagesToBottom() {
        chatMessagesContainer.scrollTop = chatMessagesContainer.scrollHeight;
    }

    // Escape user input HTML tags to avoid XSS
    function escapeHTML(str) {
        return str.replace(/[&<>'"]/g, 
            tag => ({
                '&': '&amp;',
                '<': '&lt;',
                '>': '&gt;',
                "'": '&#39;',
                '"': '&quot;'
            }[tag] || tag)
        );
    }

    // Send Message Handler
    async function handleSendMessage(messageText) {
        if (!messageText || messageText.trim() === '') return;

        // Render User message
        appendMessageBubble('user', messageText);
        scrollMessagesToBottom();

        // Show bot thinking state
        showTypingIndicator();

        const sessionId = `session-${currentUser}`;

        try {
            // Delay mock to show smooth micro-interaction typing indicator
            const minWaitPromise = new Promise(resolve => setTimeout(resolve, 650));
            
            const responsePromise = fetch('/api/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    sessionId: sessionId,
                    message: messageText
                })
            });

            // Wait for both fetch and wait timeout
            const [_, res] = await Promise.all([minWaitPromise, responsePromise]);

            if (res.ok) {
                const data = await res.json();
                removeTypingIndicator();
                appendMessageBubble('bot', data.response);
                
                // Update Sidebar Variable Inspector
                updateNLPInspector(data.sessionVariables, data.intentMatched, data.confidenceScore);
            } else {
                throw new Error('API server returned error');
            }
        } catch (error) {
            console.error('Chat API Error:', error);
            removeTypingIndicator();
            appendMessageBubble('bot', 'Oops, I encountered a communication error with my core service. Please make sure the backend server is running on port 8888 or 8081.');
            showToast('Chat service connection failure', 'error');
        }
        scrollMessagesToBottom();
    }

    // Form Listener
    chatInputForm.addEventListener('submit', (e) => {
        e.preventDefault();
        const text = chatMessageInput.value;
        chatMessageInput.value = '';
        handleSendMessage(text);
    });

    // Suggested prompt click triggers
    suggestedPromptButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            const promptText = btn.textContent.trim();
            handleSendMessage(promptText);
        });
    });

    // === 4. NLP SIDEBAR INSPECTOR RENDERING ===
    function updateNLPInspector(variables, intent, confidence) {
        if (!variables) return;

        // 1. Detected Name
        if (variables.userName) {
            nlpVarName.textContent = variables.userName;
        } else {
            nlpVarName.textContent = '—';
        }

        // 2. Detected Sentiment
        if (variables.negativeSentiment === true) {
            nlpVarSentiment.innerHTML = `<span class="pulse-dot-red"></span> Negative`;
            nlpVarSentiment.className = 'font-semibold text-rose-400 flex items-center gap-1';
        } else {
            nlpVarSentiment.innerHTML = `<span class="w-1.5 h-1.5 rounded-full bg-slate-500"></span> Neutral`;
            nlpVarSentiment.className = 'font-semibold text-slate-500 flex items-center gap-1';
        }

        // 3. Last Intent
        if (intent && intent !== 'None') {
            nlpVarIntent.textContent = intent;
        } else if (variables.lastIntent) {
            nlpVarIntent.textContent = variables.lastIntent;
        } else {
            nlpVarIntent.textContent = '—';
        }

        // 4. Confidence
        if (confidence !== undefined && confidence > 0) {
            nlpVarConfidence.textContent = `${(confidence * 100).toFixed(0)}%`;
        } else {
            nlpVarConfidence.textContent = '—';
        }
    }
});
