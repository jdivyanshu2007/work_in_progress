
console.log("this is gmail");

function createAIButton() {
    const button = document.createElement('div');

    button.className =
        'T-I J-J5-Ji ao0 v7 T-I-atl L3 ai-reply-button';

    button.style.marginRight = '8px';
    button.innerHTML = 'D Reply';

    button.setAttribute('role', 'button');
    button.setAttribute('tabindex', '0');
    button.setAttribute('data-tooltip', 'Generate AI Reply');

    return button;
}

function findComposeToolbar() {

    const selectors = [
        '.btC',
        '.aDh',
        '[role="toolbar"]',
        '.gU.Up'
    ];

    for (const selector of selectors) {

        const toolbar = document.querySelector(selector);

        if (toolbar) {
            return toolbar;
        }
    }

    return null;
}

function getEmailContent() {

    const selectors = [
        '.a3s.aiL',
        '.a3s',
        '.h7'
    ];

    for (const selector of selectors) {

        const content = document.querySelector(selector);

        if (content) {
            return content.innerText.trim();
        }
    }

    return '';
}

function insertReplyIntoGmail(reply) {

    const composeBox = document.querySelector(
        '[role="textbox"][contenteditable="true"][aria-label*="Message Body"]'
    );

    if (!composeBox) {
        console.log("Gmail compose box not found");
        return;
    }

    composeBox.focus();

    document.execCommand('insertText', false, reply);
}

function injectButton() {

    const toolbar = findComposeToolbar();

    if (!toolbar) {
        console.log("Toolbar not found");
        return;
    }

    if (toolbar.querySelector('.ai-reply-button')) {
        return;
    }

    console.log("Toolbar found, creating AI button");

    const button = createAIButton();

    button.addEventListener('click', async () => {

        try {

            button.innerHTML = 'Generating...';
            button.style.pointerEvents = 'none';

            const emailContent = getEmailContent();

            if (!emailContent) {
                throw new Error("Email content not found");
            }

            const response = await fetch(
                "http://localhost:8080/api/email/generate",
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        emailContent: emailContent,
                        tone: "professional"
                    })
                }
            );

            if (!response.ok) {
                throw new Error("API error: " + response.status);
            }

            const data = await response.text();

            insertReplyIntoGmail(data);

            button.innerHTML = 'AI Reply';

        } catch (error) {

            console.error("AI Reply error:", error);
            button.innerHTML = 'AI Reply';

        } finally {

            button.style.pointerEvents = 'auto';

        }
    });

    toolbar.insertBefore(button, toolbar.firstChild);
}


const observer = new MutationObserver(() => {

    const composeExists = document.querySelector(
        '.btC, .aDh, [role="dialog"]'
    );

    if (composeExists) {
        setTimeout(injectButton, 500);
    }
});

observer.observe(document.body, {
    childList: true,
    subtree: true
});


injectButton();
