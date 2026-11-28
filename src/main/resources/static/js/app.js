(function () {
    "use strict";

    var SESSION_ID_KEY = "genting_session_id";
    var HISTORY_KEY = "genting_chat_history";
    var TOOLTIP_KEY = "genting_tooltip_shown";

    var siteHeader = document.getElementById("top");
    var navToggle = document.getElementById("navToggle");
    var navMenu = document.getElementById("navMenu");

    var chatPanel = document.getElementById("chatPanel");
    var chatLauncher = document.getElementById("chatLauncher");
    var chatClose = document.getElementById("chatClose");
    var chatTooltip = document.getElementById("chatTooltip");
    var chatMessages = document.getElementById("chatMessages");
    var chatForm = document.getElementById("chatForm");
    var chatInput = document.getElementById("chatInput");
    var chatSend = document.getElementById("chatSend");

    var sessionId = getOrCreateSessionId();
    var conversation = loadConversation();
    var initialized = false;
    var isSending = false;

    function getOrCreateSessionId() {
        try {
            var existing = sessionStorage.getItem(SESSION_ID_KEY);
            if (existing) { return existing; }
            var created = "sess_" + Math.random().toString(36).substring(2, 11) + "_" + Date.now();
            sessionStorage.setItem(SESSION_ID_KEY, created);
            return created;
        } catch (e) {
            return "sess_" + Date.now();
        }
    }

    function loadConversation() {
        try {
            var raw = sessionStorage.getItem(HISTORY_KEY);
            if (!raw) { return []; }
            var parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : [];
        } catch (e) {
            return [];
        }
    }

    function saveConversation() {
        try {
            sessionStorage.setItem(HISTORY_KEY, JSON.stringify(conversation));
        } catch (e) {}
    }

    function handleScroll() {
        if (!siteHeader) { return; }
        if (window.scrollY > 40) { siteHeader.classList.add("scrolled"); }
        else { siteHeader.classList.remove("scrolled"); }
    }
    window.addEventListener("scroll", handleScroll, { passive: true });
    handleScroll();

    if (navToggle && navMenu) {
        navToggle.addEventListener("click", function () {
            var open = navMenu.classList.toggle("open");
            navToggle.setAttribute("aria-expanded", open ? "true" : "false");
        });
        var navAnchors = navMenu.querySelectorAll("a");
        for (var i = 0; i < navAnchors.length; i++) {
            navAnchors[i].addEventListener("click", function () {
                navMenu.classList.remove("open");
                navToggle.setAttribute("aria-expanded", "false");
            });
        }
    }

    var revealNodes = document.querySelectorAll(".reveal");
    if ("IntersectionObserver" in window) {
        var observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.classList.add("visible");
                    observer.unobserve(entry.target);
                }
            });
        }, { threshold: 0.12 });
        for (var r = 0; r < revealNodes.length; r++) { observer.observe(revealNodes[r]); }
    } else {
        for (var f = 0; f < revealNodes.length; f++) { revealNodes[f].classList.add("visible"); }
    }

    var galleryButtons = document.querySelectorAll(".gallery-item");
    var lightbox = document.getElementById("lightbox");
    var lightboxImg = document.getElementById("lightboxImg");
    var lightboxCaption = document.getElementById("lightboxCaption");
    var lightboxClose = document.getElementById("lightboxClose");
    var lightboxPrev = document.getElementById("lightboxPrev");
    var lightboxNext = document.getElementById("lightboxNext");
    var currentGalleryIndex = 0;

    function showGalleryItem(index) {
        if (!galleryButtons.length || !lightbox) { return; }
        currentGalleryIndex = (index + galleryButtons.length) % galleryButtons.length;
        var btn = galleryButtons[currentGalleryIndex];
        var img = btn.querySelector("img");
        var caption = btn.getAttribute("data-caption") || "";
        lightboxImg.src = (img && img.style.display !== "none") ? img.src : "/img/hero.svg";
        lightboxImg.alt = (img && img.alt) ? img.alt : caption;
        lightboxCaption.textContent = caption;
        lightbox.hidden = false;
    }

    function closeLightbox() {
        if (lightbox) { lightbox.hidden = true; }
    }

    for (var g = 0; g < galleryButtons.length; g++) {
        (function (idx) {
            galleryButtons[idx].addEventListener("click", function () { showGalleryItem(idx); });
        })(g);
    }
    if (lightboxClose) { lightboxClose.addEventListener("click", closeLightbox); }
    if (lightboxPrev) { lightboxPrev.addEventListener("click", function () { showGalleryItem(currentGalleryIndex - 1); }); }
    if (lightboxNext) { lightboxNext.addEventListener("click", function () { showGalleryItem(currentGalleryIndex + 1); }); }
    if (lightbox) {
        lightbox.addEventListener("click", function (e) { if (e.target === lightbox) { closeLightbox(); } });
    }

    setTimeout(function () {
        if (!chatPanel || !chatPanel.hidden || !chatTooltip) { return; }
        try {
            if (sessionStorage.getItem(TOOLTIP_KEY) === "1") { return; }
            sessionStorage.setItem(TOOLTIP_KEY, "1");
        } catch (e) {}
        chatTooltip.hidden = false;
        setTimeout(function () { if (chatTooltip) { chatTooltip.hidden = true; } }, 7000);
    }, 4000);


function formatMarkdown(text) {
    var safe = String(text || "");

    // Escape HTML to prevent unwanted HTML or script injection.
    safe = safe.replace(/&/g, "&amp;")
               .replace(/</g, "&lt;")
               .replace(/>/g, "&gt;")
               .replace(/"/g, "&quot;")
               .replace(/'/g, "&#39;");

    // Bold and italic formatting.
    safe = safe.replace(/\*\*(.+?)\*\*/g, "<strong>$1</strong>");
    safe = safe.replace(/\*(.+?)\*/g, "<em>$1</em>");

    // Convert bullet points.
    safe = safe.replace(/^\s*[-*]\s+(.+)$/gm, "<li>$1</li>");

    // Group consecutive list items.
    safe = safe.replace(/(<li>.*?<\/li>\n?)+/g, function (list) {
        return "<ul>" + list + "</ul>";
    });

    // Convert line breaks.
    safe = safe.replace(/\n/g, "<br>");

    return safe;
}





    function renderMessage(sender, text, sourceQuestion) {
        var row = document.createElement("div");
        row.className = "msg-row " + sender;

        var bubble = document.createElement("div");
        bubble.className = "msg-bubble";
        if (sender === "bot") {
    bubble.innerHTML = formatMarkdown(text);
} else {
    bubble.textContent = text;
}
        row.appendChild(bubble);

        if (sender === "bot" && sourceQuestion) {
            var src = document.createElement("div");
            src.className = "msg-source";
            src.textContent = "Source: " + sourceQuestion;
            row.appendChild(src);
        }

        chatMessages.appendChild(row);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    function renderSuggestionChips(suggestions) {
        if (!suggestions || !suggestions.length) { return; }
        var wrap = document.createElement("div");
        wrap.className = "chips-wrap";
        for (var i = 0; i < suggestions.length; i++) {
            (function (qText) {
                var chip = document.createElement("button");
                chip.type = "button";
                chip.className = "chip-btn";
                chip.textContent = qText;
                chip.addEventListener("click", function () { sendMessage(qText); });
                wrap.appendChild(chip);
            })(suggestions[i]);
        }
        chatMessages.appendChild(wrap);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    function showTypingIndicator() {
        var row = document.createElement("div");
        row.className = "msg-row bot";
        row.id = "typingRow";
        var bubble = document.createElement("div");
        bubble.className = "msg-bubble";
        var dots = document.createElement("div");
        dots.className = "typing-dots";
        dots.appendChild(document.createElement("span"));
        dots.appendChild(document.createElement("span"));
        dots.appendChild(document.createElement("span"));
        bubble.appendChild(dots);
        row.appendChild(bubble);
        chatMessages.appendChild(row);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    function removeTypingIndicator() {
        var existing = document.getElementById("typingRow");
        if (existing && existing.parentNode) { existing.parentNode.removeChild(existing); }
    }

    function initChatView() {
        if (initialized) { return; }
        initialized = true;

        var greeting = "Hi! I'm Genting Tourism. Ask me about Genting Highlands: attractions, getting there, food, weather and tips.";
        renderMessage("bot", greeting, null);

        if (conversation.length > 0) {
            for (var i = 0; i < conversation.length; i++) {
                var item = conversation[i];
                renderMessage(item.sender, item.text, item.source || null);
            }
        }

        fetch("/api/suggestions")
            .then(function (res) {
                if (!res.ok) { throw new Error("Failed suggestions"); }
                return res.json();
            })
            .then(function (list) {
                if (conversation.length === 0) { renderSuggestionChips(list); }
            })
            .catch(function () {});
    }

    function setSendingState(sending) {
        isSending = sending;
        chatInput.disabled = sending;
        chatSend.disabled = sending;
    }

    function sendMessage(rawText) {
        if (isSending) { return; }
        var text = (rawText !== undefined && rawText !== null) ? String(rawText) : chatInput.value;
        var displayText = text.trim();

        if (displayText.length > 0) {
            renderMessage("user", displayText, null);
            conversation.push({ sender: "user", text: displayText });
            saveConversation();
        }

        chatInput.value = "";
        setSendingState(true);
        showTypingIndicator();

        var body = "message=" + encodeURIComponent(text) + "&session_id=" + encodeURIComponent(sessionId);

        fetch("/api/chat", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
            body: body
        })
            .then(function (res) {
                if (!res.ok) { throw new Error("Server error"); }
                return res.json();
            })
            .then(function (data) {
                removeTypingIndicator();
                var answer = (data && data.answer) ? data.answer : "Sorry, something went wrong. Please try again shortly.";
                var sourceQuestion = null;
                if (data && data.type === "answer" && Array.isArray(data.sources) && data.sources.length > 0) {
                    sourceQuestion = data.sources[0].question;
                }
                renderMessage("bot", answer, sourceQuestion);
                conversation.push({ sender: "bot", text: answer, source: sourceQuestion });
                saveConversation();
            })
            .catch(function () {
                removeTypingIndicator();
                var errText = "Sorry, I can't reach the server right now. Please try again in a moment.";
                renderMessage("bot", errText, null);
            })
            .finally(function () {
                setSendingState(false);
                chatInput.focus();
            });
    }

    function openChat(optionalQuestion) {
        if (chatTooltip) { chatTooltip.hidden = true; }
        chatPanel.hidden = false;
        chatLauncher.setAttribute("aria-expanded", "true");
        initChatView();
        chatInput.focus();
        if (optionalQuestion && String(optionalQuestion).trim().length > 0) {
            sendMessage(String(optionalQuestion).trim());
        }
    }

    function closeChat() {
        chatPanel.hidden = true;
        chatLauncher.setAttribute("aria-expanded", "false");
    }

    window.openChat = openChat;

    if (chatLauncher) {
        chatLauncher.addEventListener("click", function () {
            if (chatPanel.hidden) { openChat(); } else { closeChat(); }
        });
    }
    if (chatClose) { chatClose.addEventListener("click", closeChat); }
    if (chatForm) {
        chatForm.addEventListener("submit", function (e) { e.preventDefault(); sendMessage(chatInput.value); });
    }

    document.addEventListener("keydown", function (e) {
        if (e.key === "Escape") {
            if (lightbox && !lightbox.hidden) { closeLightbox(); return; }
            if (chatPanel && !chatPanel.hidden) { closeChat(); }
        } else if (lightbox && !lightbox.hidden) {
            if (e.key === "ArrowLeft") { showGalleryItem(currentGalleryIndex - 1); }
            else if (e.key === "ArrowRight") { showGalleryItem(currentGalleryIndex + 1); }
        }
    });
})();
