package com.ayydxn.luminescent.demo;

import com.ayydxn.luminescent.LuminescentClientMod;
import com.ayydxn.luminescent.core.UltralightView;
import com.ayydxn.luminescent.gui.hud.LuminescentHudOverlay;
import net.minecraft.util.Identifier;

public class ExampleHUDOverlay extends LuminescentHudOverlay
{
    public ExampleHUDOverlay()
    {
        super(Identifier.of(LuminescentClientMod.MOD_ID, "example_health_hud"));
    }

    @Override
    protected void onInit(UltralightView view)
    {
        view.loadHTML("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8" />
                  <title>Health HUD</title>
                  <style>
                    *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
                
                    html, body {
                      background: transparent;
                      overflow: hidden;
                      font-family: system-ui, sans-serif;
                      font-size: 11px;
                      color: #fff;
                      -webkit-font-smoothing: antialiased;
                    }
                
                    .hud-root {
                      display: flex;
                      flex-direction: column;
                      gap: 5px;
                      padding: 8px 10px;
                      background: rgba(0, 0, 0, 0.55);
                      border-radius: 10px;
                      border: 1px solid rgba(255, 255, 255, 0.08);
                    }
                
                    .stat-row {
                      display: flex;
                      align-items: center;
                      gap: 6px;
                    }
                
                    .stat-icon {
                      width: 14px;
                      flex-shrink: 0;
                      display: flex;
                      align-items: center;
                      justify-content: center;
                    }
                
                    .bar-bg {
                      flex: 1;
                      height: 8px;
                      background: rgba(255, 255, 255, 0.1);
                      border-radius: 4px;
                      overflow: hidden;
                    }
                
                    .bar-fill {
                      height: 100%;
                      border-radius: 4px;
                    }
                
                    .bar-fill.health { background: linear-gradient(90deg, #e53e3e, #fc8181); }
                    .bar-fill.hunger { background: linear-gradient(90deg, #dd6b20, #fbb24e); }
                    .bar-fill.air    { background: linear-gradient(90deg, #3182ce, #90cdf4); }
                
                    .stat-text {
                      width: 38px;
                      text-align: right;
                      color: rgba(255, 255, 255, 0.7);
                      font-size: 10px;
                      flex-shrink: 0;
                    }
                
                    .air-row { display: none; }
                    .air-row.visible { display: flex; }
                  </style>
                </head>
                <body>
                <div class="hud-root">
                
                  <div class="stat-row">
                    <span class="stat-icon">
                      <svg width="10" height="9" viewBox="0 0 10 9" fill="none">
                        <path d="M5 8.5C5 8.5 0.5 5.5 0.5 2.5C0.5 1.12 1.62 0 3 0C3.93 0 4.74 0.5 5 1C5.26 0.5 6.07 0 7 0C8.38 0 9.5 1.12 9.5 2.5C9.5 5.5 5 8.5 5 8.5Z" fill="#fc8181"/>
                      </svg>
                    </span>
                    <div class="bar-bg">
                      <div class="bar-fill health" id="bar-health" style="width:100%"></div>
                    </div>
                    <span class="stat-text" id="txt-health">20 / 20</span>
                  </div>
                
                  <div class="stat-row">
                    <span class="stat-icon">
                      <svg width="11" height="9" viewBox="0 0 11 9" fill="none">
                        <rect x="0.5" y="4" width="10" height="4.5" rx="1" fill="#fbb24e"/>
                        <path d="M2 4V1.5C2 0.67 2.67 0 3.5 0H7.5C8.33 0 9 0.67 9 1.5V4" stroke="#fbb24e" stroke-width="1.2" fill="none"/>
                      </svg>
                    </span>
                    <div class="bar-bg">
                      <div class="bar-fill hunger" id="bar-hunger" style="width:100%"></div>
                    </div>
                    <span class="stat-text" id="txt-hunger">20 / 20</span>
                  </div>
                
                  <div class="stat-row air-row" id="air-row">
                    <span class="stat-icon">
                      <svg width="12" height="8" viewBox="0 0 12 8" fill="none">
                        <path d="M1 4C1 4 3 1 6 1C9 1 11 4 11 4C11 4 9 7 6 7C3 7 1 4 1 4Z" stroke="#90cdf4" stroke-width="1" fill="none"/>
                        <circle cx="6" cy="4" r="1.5" fill="#90cdf4"/>
                      </svg>
                    </span>
                    <div class="bar-bg">
                      <div class="bar-fill air" id="bar-air" style="width:100%"></div>
                    </div>
                    <span class="stat-text" id="txt-air"></span>
                  </div>
                
                </div>
                
                <script>
                  window.addEventListener('luminescent:statsUpdate', (e) => {
                    const d = e.detail;
                
                    const hPct = Math.max(0, Math.min(100, (d.health / d.maxHealth) * 100));
                    document.getElementById('bar-health').style.width = hPct + '%';
                    document.getElementById('txt-health').textContent =
                        Math.ceil(d.health) + ' / ' + Math.ceil(d.maxHealth);
                
                    const hungerPct = Math.max(0, Math.min(100, (d.hunger / 20) * 100));
                    document.getElementById('bar-hunger').style.width = hungerPct + '%';
                    document.getElementById('txt-hunger').textContent = d.hunger + ' / 20';
                
                    const airRow = document.getElementById('air-row');
                    if (d.air >= d.maxAir) {
                      airRow.classList.remove('visible');
                    } else {
                      airRow.classList.add('visible');
                      const airPct = Math.max(0, Math.min(100, (d.air / d.maxAir) * 100));
                      document.getElementById('bar-air').style.width = airPct + '%';
                      document.getElementById('txt-air').textContent =
                          Math.ceil((d.air / d.maxAir) * 100) + '%';
                    }
                  });
                </script>
                </body>
                </html>
                """);
    }

    @Override
    public void tick(UltralightView view)
    {
    }

    @Override
    public boolean shouldReceiveInput()
    {
        return false;
    }

    @Override
    public int getWidth(int screenWidth)
    {
        return 220;
    }

    @Override
    public int getHeight(int screenHeight)
    {
        return 105;
    }
}
