package com.ayydxn.luminescent.demo;

import com.ayydxn.luminescent.core.UltralightView;
import com.ayydxn.luminescent.gui.screen.LuminescentScreen;
import net.minecraft.text.Text;

public class ExampleScreen extends LuminescentScreen
{
    public ExampleScreen()
    {
        super(Text.literal("Example"), false);
    }

    @Override
    protected void onInit(UltralightView view)
    {
        view.loadHTML("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                  <title>Luminescent Demo</title>
                
                  <!--
                    Tailwind CSS via CDN — for production compile offline with PostCSS/CLI.
                    Ultralight ships a full WebKit engine so CDN scripts work fine in dev.
                  -->
                  <script src="https://cdn.tailwindcss.com"></script>
                
                  <style>
                    /* Make the page background transparent so Minecraft shows through */
                    html, body {
                      margin: 0;
                      padding: 0;
                      background: transparent;
                      overflow: hidden;
                      font-family: 'Inter', system-ui, sans-serif;
                    }
                
                    /* Smooth fade-in */
                    #app {
                      animation: fadeIn 0.2s ease-out;
                    }
                    @keyframes fadeIn {
                      from { opacity: 0; transform: scale(0.97); }
                      to   { opacity: 1; transform: scale(1); }
                    }
                  </style>
                </head>
                <body>
                
                <div id="app" class="flex items-center justify-center w-screen h-screen">
                  <!-- Glassmorphism card -->
                  <div class="bg-gray-900/80 backdrop-blur-sm border border-gray-700/60
                              rounded-2xl shadow-2xl p-8 w-[420px] text-white">
                
                    <!-- Header -->
                    <div class="flex items-center justify-between mb-6">
                      <h1 class="text-2xl font-bold tracking-tight">✨ Luminescent</h1>
                      <button id="btn-close"
                              class="text-gray-400 hover:text-white transition-colors text-xl leading-none">✕</button>
                    </div>
                
                    <!-- Player info (populated via JS event) -->
                    <p class="text-gray-400 text-sm mb-6">
                      Logged in as <span id="player-name" class="text-indigo-400 font-semibold">…</span>
                    </p>
                
                    <!-- Chat input demo -->
                    <div class="mb-4">
                      <label class="block text-xs text-gray-400 uppercase tracking-wide mb-1">Send chat</label>
                      <div class="flex gap-2">
                        <input id="chat-input"
                               type="text"
                               placeholder="Type a message…"
                               class="flex-1 bg-gray-800 border border-gray-600 rounded-lg px-3 py-2
                                      text-sm text-white placeholder-gray-500
                                      focus:outline-none focus:ring-2 focus:ring-indigo-500
                                      focus:border-transparent transition" />
                        <button id="btn-send"
                                class="bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium
                                       px-4 py-2 rounded-lg transition-colors">
                          Send
                        </button>
                      </div>
                    </div>
                
                    <!-- Status bar -->
                    <div id="status" class="text-xs text-gray-500 text-right h-4"></div>
                
                    <!-- Bottom actions -->
                    <div class="mt-6 flex gap-3 justify-end">
                      <button id="btn-close-main"
                              class="bg-gray-700 hover:bg-gray-600 text-white text-sm
                                     font-medium px-5 py-2 rounded-lg transition-colors">
                        Close
                      </button>
                    </div>
                  </div>
                </div>
                
                <script>
                  // ── Luminescent event listeners ──────────────────────────────────────────
                
                  // Receive player info from Java
                  window.addEventListener('luminescent:playerInfo', (e) => {
                    const name = e.detail?.name ?? 'Unknown';
                    document.getElementById('player-name').textContent = name;
                  });
                
                  // ── UI interactions ──────────────────────────────────────────────────────
                
                  function setStatus(msg, isError = false) {
                    const el = document.getElementById('status');
                    el.textContent = msg;
                    el.className = `text-xs text-right h-4 ${isError ? 'text-red-400' : 'text-green-400'}`;
                    setTimeout(() => { el.textContent = ''; el.className = 'text-xs text-gray-500 text-right h-4'; }, 2000);
                  }
                
                  function sendChat() {
                    const input = document.getElementById('chat-input');
                    const msg = input.value.trim();
                    if (!msg) return;
                    const result = window.nativeSendChat(msg);
                    if (result === 'ok') {
                      setStatus('Message sent ✓');
                      input.value = '';
                    } else {
                      setStatus('Nothing to send', true);
                    }
                  }
                
                  document.getElementById('btn-send').addEventListener('click', sendChat);
                  document.getElementById('chat-input').addEventListener('keydown', (e) => {
                    if (e.key === 'Enter') sendChat();
                  });
                
                  document.getElementById('btn-close').addEventListener('click', () => {
                    window.nativeClose();
                  });
                  document.getElementById('btn-close-main').addEventListener('click', () => {
                    window.nativeClose();
                  });
                </script>
                </body>
                </html>
               
                """);
    }
}
