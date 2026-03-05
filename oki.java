function startGame() {
    const nameInput = document.getElementById('playerName').value.trim();
    const vaultCode = document.getElementById('vaultCode').value.trim();

    if (!nameInput) {
        return alert("Cậu chưa nhập tên kìa!");
    }
    
    // Kiểm tra mật mã vui vui
    if (vaultCode !== "0803") {
        return alert("Sai mật mã rồi! Gợi ý là ngày lễ sắp tới gồm 4 chữ số nhé 😉");
    }

    currentPlayer = nameInput;
    
    // Ẩn màn hình đăng nhập bằng hiệu ứng mờ dần
    const loginScreen = document.getElementById('loginScreen');
    loginScreen.style.transition = "opacity 0.5s ease";
    loginScreen.style.opacity = "0";
    
    setTimeout(() => {
        loginScreen.style.display = 'none';
        initBoard();
        startTimer();
    }, 500);
}
// SỬA ĐOẠN ATTACKS NÀY
            db.ref('attacks').limitToLast(1).on('child_added', snap => {
                let latest = snap.val();
                if(latest.target.toLowerCase() === currentUser.toLowerCase() && latest.time > lastAttackTime) {
                    lastAttackTime = Date.now(); 
                    if(latest.type === 'scare') { let jump = document.getElementById('jumpscareOverlay'); let sound = document.getElementById('sfxJumpscare'); if(jump && sound) { jump.style.display = 'block'; sound.play().catch(()=>{}); setTimeout(() => jump.style.display = 'none', 1500); } } 
                    else if(latest.type === 'frog') { playSfx('sfxError'); if(typeof triggerFrogRain === 'function') triggerFrogRain(); Swal.fire({title: 'Ọp Ộp! 🐸', html: `<b>${latest.attacker}</b> thả ếch vào bạn!`, background: 'rgba(200,255,200,0.9)', confirmButtonColor: '#27ae60'}); } 
                    else if (latest.type === 'bomb' && document.getElementById('phase2Screen').style.display === 'flex') { playSfx('sfxError'); Swal.fire({ title: 'BÁO ĐỘNG! 💥', html: `Bị <b>${latest.attacker}</b> ném bom!<br>Cộng 2 câu hỏi!`, icon: 'warning', confirmButtonColor: '#ff4757' }); }
                    // THÊM ĐOẠN CÀ CHUA NÀY VÀO TRONG IF
                    else if (latest.type === 'tomatoSplat') { 
                        playSfx('sfxError'); let splat = document.getElementById('tomatoSplatOverlay');
                        if(splat) { splat.style.display = 'flex'; setTimeout(()=>splat.style.display='none', 2500); }
                    }
                }
            });

            // DÁN THÊM ĐOẠN CƯỚP ĐIỂM (P5) NÀY VÀO NGAY SAU ĐÓ
            db.ref('p5_events').limitToLast(1).on('child_added', snap => {
                let data = snap.val();
                if(data.to === currentUser.toLowerCase() && document.getElementById('phase5Screen').style.display === 'flex') {
                    if(data.type === 'steal') {
                        p5_score -= data.amount; if(p5_score < 0) p5_score = 0; document.getElementById('p5Score').innerText = p5_score;
                        showToast(`Bị ${data.from} cướp điểm!`, '🥷'); playSfx('sfxError');
                    } else if (data.type === 'swap') {
                        p5_score = data.newScore; document.getElementById('p5Score').innerText = p5_score;
                        showToast(`Bị ${data.from} hoán đổi điểm!`, '🔄'); playSfx('sfxError');
                    }
                }
            });

        let lastHoverTime = 0;
        document.addEventListener('DOMContentLoaded', () => {
            const buttons = document.querySelectorAll('button, .phase-card, .btn-social, .avatar-box, .shop-item, .window-header');
            buttons.forEach(btn => { 
                btn.addEventListener('mouseenter', () => {
                    if (Date.now() - lastHoverTime > 150) { playSfx('sfxHover'); lastHoverTime = Date.now(); }
                }); 
            });
        });

        const firebaseConfig = { 
            apiKey: "AIzaSyAaXRTaRAuDakIecwzFSoJcT2oVetg-8I4", 
            authDomain: "huybao123.firebaseapp.com", 
            databaseURL: "https://huybao123-default-rtdb.asia-southeast1.firebasedatabase.app", 
            projectId: "huybao123", 
            storageBucket: "huybao123.firebasestorage.app", 
            messagingSenderId: "755614917935", 
            appId: "1:755614917935:web:2ec953fed54b2554926dda" 
        };
        firebase.initializeApp(firebaseConfig); 
        const db = firebase.database();

        let currentUser = ""; let isAdmin = false; let userProgress = 1; 
        let globalGameStatus = 'open'; let usersData = {}; 
        let myAvatar = localStorage.getItem('myAvatar') || '🐍';
        
        let userScore = 0; let userCoins = 0;
        let inv = { bomb: 0, freeze: 0, scare: 0, tomato: 0, frog: 0, ninja: 0, shield: 0 };
        let myFreezeTime = 0; let myShieldUntil = 0; 
        let lastChatTime = 0, lastEmoteTime = 0, lastAttackTime = 0; let lastFeedTime = Date.now();
        let serverTimeOffset = 0; let previousRank = null;
        let mamaBuffUntil = 0; // Biến lưu buff x2
        let p5_baseScore = 0; // Biến lưu điểm mượn
        const adminRoles = ['admin', 'admin1', 'admin2'];

        const qBank = [ 
            { id: 'q1', title: 'Hiệu Bộ', text: 'Thầy hiệu trưởng trường mình dạy môn gì?', opts: ['A. Toán', 'B. Lý', 'C. Hóa', 'D. Sinh'], ans: 0 }, 
            { id: 'q2', title: 'Phòng Lab', text: 'Hóa chất nào dùng để tráng gương?', opts: ['A. NaCl', 'B. AgNO3/NH3', 'C. H2SO4', 'D. NaOH'], ans: 1 }, 
            { id: 'q3', title: 'Sân Khấu', text: 'CLB nào hay chiếm sân khấu tập nhảy?', opts: ['A. PECY', 'B. LQD Music', 'C. Nhiếp ảnh', 'D. Bóng rổ'], ans: 0 }, 
            { id: 'q4', title: 'Căn tin', text: 'Món "quốc dân" bán chạy nhất căn tin?', opts: ['A. Bánh mì', 'B. Mì tôm', 'C. Xôi', 'D. Trà sữa'], ans: 1 }, 
            { id: 'q5', title: 'Thư viện', text: 'Để mượn sách thư viện cần đưa ra thứ gì?', opts: ['A. Tiền mặt', 'B. Thẻ Học Sinh', 'C. Căn cước', 'D. Không cần gì'], ans: 1 }, 
            { id: 'q6', title: 'Thể Chất', text: 'Môn học nào HS hay viện cớ trốn nhất?', opts: ['A. Cầu lông', 'B. Chạy bền', 'C. Bóng rổ', 'D. Bơi lội'], ans: 1 }, 
            { id: 'q7', title: 'Nhà Xe', text: 'Cổng gửi xe mở lúc mấy giờ sáng?', opts: ['A. 6h00', 'B. 6h15', 'C. 6h30', 'D. 6h45'], ans: 2 }, 
            { id: 'q8', title: 'Giám thị', text: 'Lỗi nào bị các thầy cô giám thị phạt nặng nhất?', opts: ['A. Đi trễ', 'B. Nhuộm tóc', 'C. Vô lễ', 'D. Cúp học'], ans: 2 } 
        ];

        // HÀM TOGGLE CỬA SỔ CHUNG
        window.toggleWindow = function(id) {
            playSfx('sfxClick');
            let content = document.getElementById(id);
            if(content.classList.contains('collapsed')) { content.classList.remove('collapsed'); } 
            else { content.classList.add('collapsed'); }
        }
        function toggleStats() {
            let s = document.getElementById('globalUserStats');
            let i = document.querySelector('#btnToggleStats i');
            if(s.classList.contains('hidden')) { s.classList.remove('hidden'); i.className = 'bx bx-hide';} 
            else { s.classList.add('hidden'); i.className = 'bx bx-show';}
        }
        function toggleMainMenu() {
            playSfx('sfxClick');
            const p = document.getElementById('unifiedMenuPanel');
            const b = document.getElementById('btnOpenMenu');
            if(p.style.display === 'none' || p.style.display === '') { p.style.display = 'flex'; b.innerHTML = "<i class='bx bx-x' style='font-size:24px;'></i>"; } 
            else { p.style.display = 'none'; b.innerHTML = "<i class='bx bx-menu' style='margin-right:5px;'></i> MỞ MENU"; }
        }
        function changeDashPage(page) {
            playSfx('sfxClick');
            if (page === 1) { document.getElementById('dashboardPage1').style.display = 'grid'; document.getElementById('dashboardPage2').style.display = 'none'; document.getElementById('btnPage1').style.opacity = '1'; document.getElementById('btnPage2').style.opacity = '0.5'; } 
            else { document.getElementById('dashboardPage1').style.display = 'none'; document.getElementById('dashboardPage2').style.display = 'grid'; document.getElementById('btnPage1').style.opacity = '0.5'; document.getElementById('btnPage2').style.opacity = '1'; }
            initTilt(); 
        }

        function updateHubUI() {
            const p2 = document.getElementById('cardPhase2'); const p3 = document.getElementById('cardPhase3'); 
            const p4 = document.getElementById('cardPhase4'); const p5 = document.getElementById('cardPhase5');
            const p6 = document.getElementById('cardPhase6'); const p7 = document.getElementById('cardPhase7'); const p8 = document.getElementById('cardPhase8');
            
            if(userProgress >= 2) { p2.classList.remove('locked'); p2.querySelector('p').innerText = "Đã mở khóa!"; }
            if(userProgress >= 3) { 
                p3.classList.remove('locked'); p3.querySelector('p').innerText = "Đã mở khóa!"; 
                let btnCard = document.getElementById('btnProfileCard'); if(btnCard) btnCard.style.display = 'block';
                let notifKey = 'unlockedCard_v2_' + currentUser.toLowerCase();
                if (!localStorage.getItem(notifKey)) {
                    localStorage.setItem(notifKey, 'true');
                    setTimeout(() => {
                        playSfx('sfxWin'); confetti({ particleCount: 200, spread: 120, origin: { y: 0.5 } });
                        Swal.fire({
                            title: '🎉 XUẤT SẮC! 🎉',
                            html: '<h3 style="color:#ff4757; margin-bottom:10px;">Bạn đã hoàn thành thử thách!</h3><p style="font-weight:bold; color:#555; font-size:16px;">Hệ thống đã cấp cho bạn <b style="color:#1e90ff;">THẺ CĂN CƯỚC KỶ NIỆM 8/3</b>.<br><br>Hãy bấm vào nút <b style="color:#ff758c;">🎴 XEM THẺ CĂN CƯỚC KỶ NIỆM</b> nhấp nháy ở ngoài Sảnh Chính để nhận và trang trí thẻ nhé!</p>',
                            icon: 'success', confirmButtonText: 'NHẬN THẺ NGAY! 💖', confirmButtonColor: '#ff7eb3', backdrop: `rgba(0,0,0,0.85)`
                        });
                    }, 800); 
                }
            }
            if(userProgress >= 4) { p4.classList.remove('locked'); p4.querySelector('p').innerText = "Vào Quay Nào!"; }
            if(userProgress >= 5) { p5.classList.remove('locked'); p5.querySelector('p').innerText = "Khởi Động"; }
            if(userProgress >= 6 && p6) { p6.classList.remove('locked'); p6.querySelector('p').innerText = "Mở Khóa!"; }
            if(userProgress >= 7 && p7) { p7.classList.remove('locked'); p7.querySelector('p').innerText = "Vào Chơi!"; }
            if(userProgress >= 8 && p8) { p8.classList.remove('locked'); p8.querySelector('p').innerText = "Sẵn Sàng!"; }
            initTilt();
        }

        function initTilt() {
            if(typeof VanillaTilt !== 'undefined') {
                const cards = document.querySelectorAll(".phase-card"); cards.forEach(c => { if(c.vanillaTilt) c.vanillaTilt.destroy(); });
                VanillaTilt.init(document.querySelectorAll(".phase-card:not(.locked)"), { max: 15, speed: 400, perspective: 800, scale: 1.05, glare: true, "max-glare": 0.4 });
            }
        }

        function openPhase(num) {
            if (globalGameStatus === 'locked' && !isAdmin) return Swal.fire({title:'Server Khóa 🛑', text:'Trò chơi bị tạm dừng!', icon:'warning', background:'rgba(255,255,255,0.95)', color:'#333'});
            if (num > userProgress && !isAdmin) return playSfx('sfxError'); 
            if (num === 2 && !localStorage.getItem('myAvatar') && !isAdmin) {
                return Swal.fire({ title: 'Chọn Thú Cưng Nhập Vai', html: `<div style="display:flex; justify-content:center; flex-wrap: wrap; gap:15px; margin-top:10px;"><div class="avatar-box" onclick="setAvatar('🐱')">🐱</div><div class="avatar-box" onclick="setAvatar('🐶')">🐶</div><div class="avatar-box" onclick="setAvatar('🐰')">🐰</div><div class="avatar-box" onclick="setAvatar('🐍')">🐍</div><div class="avatar-box" onclick="setAvatar('🦊')">🦊</div><div class="avatar-box" onclick="setAvatar('🐼')">🐼</div><div class="avatar-box" onclick="setAvatar('🐻')">🐻</div><div class="avatar-box" onclick="setAvatar('🐯')">🐯</div><div class="avatar-box" onclick="setAvatar('🐧')">🐧</div><div class="avatar-box" onclick="setAvatar('🐷')">🐷</div></div>`, showConfirmButton: false, background: 'rgba(255,255,255,0.95)' });
            }
            
            document.getElementById('dashboardScreen').style.display = 'none'; 
            document.getElementById('btnOpenMenu').style.display = 'none';
            document.getElementById('unifiedMenuPanel').style.display = 'none';
            document.querySelectorAll('.game-view').forEach(el => el.style.display = 'none');
            document.getElementById('globalStatsContainer').style.display = 'flex'; 
            
            if (num === 1) startPhase1(); 
            if (num === 2) { document.getElementById('phase2Screen').style.display = 'flex'; initPhase2(); } 
            if (num === 3) { document.getElementById('phase3Screen').style.display = 'flex'; window.initPhase3(); } 
            if (num === 4) { document.getElementById('phase4Screen').style.display = 'flex'; initWheel(); }
            if (num === 5) { document.getElementById('phase5Screen').style.display = 'flex'; window.initPhase5(); } 
            if (num === 6) { document.getElementById('phase6Screen').style.display = 'flex'; initPhase6(); } 
            if (num === 7) { document.getElementById('phase7Screen').style.display = 'flex'; initPhase7(); } 
            if (num === 8) { document.getElementById('phase8Screen').style.display = 'flex'; initPhase8(); } 
        }

        function backToHub() {
            clearInterval(timerInterval); 
            p5_isGameRunning = false; clearInterval(p5_timerInterval); clearInterval(p5_spawner);
            document.querySelectorAll('.game-view').forEach(el => el.style.display = 'none');
            document.getElementById('dashboardScreen').style.display = 'flex'; 
            document.getElementById('globalStatsContainer').style.display = 'flex'; 
            
            document.getElementById('btnOpenMenu').style.display = 'block';
            document.getElementById('btnOpenMenu').innerHTML = "<i class='bx bx-menu' style='margin-right:5px;'></i> MỞ MENU";
            
            updateHubUI();
        }
        function setAvatar(emoji) { playSfx('sfxClick'); localStorage.setItem('myAvatar', emoji); myAvatar = emoji; Swal.close(); openPhase(2); }
        function showNextPhaseAlert(nextPhaseNum) { Swal.fire({ title: 'Hoàn Thành Xuất Sắc! 🎉', icon: 'success', showCancelButton: true, confirmButtonText: '🚀 Chơi Tiếp Phase ' + nextPhaseNum, cancelButtonText: '🔙 Về Sảnh', confirmButtonColor: '#2ecc71', cancelButtonColor: '#95a5a6', allowOutsideClick: false, background:'#fff', color:'#333' }).then((result) => { if (result.isConfirmed) { openPhase(nextPhaseNum); } else { backToHub(); } }); }

        // ========================================================
        // 2. AUDIO & TOASTS
        // ========================================================
        const bgMusic = document.getElementById('bgMusic'); let isSfxMuted = false, lastSfxVol = 0.8;
        const playSfx = (id) => { const a = document.getElementById(id); if(a && !isSfxMuted) { a.volume = document.getElementById('volSfx').value; a.currentTime = 0; a.play().catch(()=>{}); } };
        function updateVol(type) { if(type === 'bgm') bgMusic.volume = document.getElementById('volBgm').value; }
        function toggleAudioPanel() { const p = document.getElementById('audioPanel'), i = document.querySelector('#toggleAudioBtn i'); if(p.style.display==='none'){p.style.display='flex';i.className='bx bx-x';}else{p.style.display='none';i.className='bx bx-slider-alt';} playSfx('sfxClick'); }
        function toggleBgm() { const i = document.querySelector('#btnBgm i'); if(!bgMusic.paused){bgMusic.pause();i.className='bx bx-music';}else{bgMusic.play().catch(()=>{});i.className='bx bxs-music';} playSfx('sfxClick'); }
        function toggleSfx() { const i = document.querySelector('#btnSfx i'); const s = document.getElementById('volSfx'); if(!isSfxMuted){lastSfxVol=s.value;s.value=0;i.className='bx bxs-volume-mute';isSfxMuted=true;}else{s.value=lastSfxVol>0?lastSfxVol:0.8;i.className='bx bxs-volume-full';isSfxMuted=false;playSfx('sfxClick');} }

        function pushFeed(msg, icon) { db.ref('live_feed').push({ text: msg, icon: icon, time: Date.now() }); }
        function showToast(msg, icon) { 
            const t = document.createElement('div'); t.className = 'live-toast'; 
            t.innerHTML = `<span style="font-size:24px;">${icon}</span><span style="flex:1;">${msg}</span><button onclick="this.parentElement.remove()">✖</button>`; 
            document.getElementById('liveToastContainer').appendChild(t); 
            setTimeout(() => { if(t.parentElement) t.remove(); }, 5000); 
        }

        // ========================================================
        // 3. SOCIAL BAR & CHAT
        // ========================================================
        function toggleChat() {
            const chatBox = document.getElementById('chatFloatingBox'); const btnToggle = document.getElementById('btnChatToggle');
            if(chatBox.style.display === 'none' || chatBox.style.display === '') { chatBox.style.display = 'flex'; btnToggle.style.display = 'none'; setTimeout(() => document.getElementById('chatInput').focus(), 100); } 
            else { chatBox.style.display = 'none'; btnToggle.style.display = 'flex'; } playSfx('sfxClick');
        }
        function sendChatMsg() {
            let inp = document.getElementById('chatInput'); let msg = inp.value.trim();
            if(!msg) return; if(Date.now() - lastChatTime < 3000) return showToast('Chat chậm lại xíu!', '⏳');
            lastChatTime = Date.now(); 
            db.ref('chat_global').push({ sender: currentUser, avatar: myAvatar, text: msg.substring(0,60), time: Date.now() }); 
            inp.value = '';
        }

        // ========================================================
        // 4. LOGIN & INIT 
        // ========================================================
        let slideIdx = 0, slideInterval;
        function startSlideshow() {
            const slides = document.querySelectorAll('.desktop-slideshow .bg-slide'); if(slides.length === 0) return;
            slideInterval = setInterval(() => { slides[slideIdx].classList.remove('active'); slideIdx = (slideIdx + 1) % slides.length; slides[slideIdx].classList.add('active'); }, 5000);
        } startSlideshow();

        window.onload = () => {
            let savedName = localStorage.getItem('myVaultName'); let savedPass = localStorage.getItem('myVaultPass');
            if (savedName && savedPass) { document.getElementById('playerName').value = savedName; document.getElementById('vaultCode').value = savedPass; loginUser(); }
            if(typeof VanillaTilt !== 'undefined') { VanillaTilt.init(document.querySelectorAll("[data-tilt]"), { max: 15, speed: 400, glare: true, "max-glare": 0.3 }); }
        };

        function loginUser() {
            try {
                const name = document.getElementById('playerName').value.trim(); const pass = document.getElementById('vaultCode').value.trim();
                if (!name) return Swal.fire({title:'Oops', text:'Nàng nhập tên vào nhé!', icon:'warning', background:'rgba(255,255,255,0.95)', color:'#333'});
                if (pass.length < 6 && !adminRoles.includes(name.toLowerCase())) return Swal.fire({title:'Cảnh báo', text:'Mật khẩu tối thiểu 6 ký tự!', icon:'error', background:'rgba(255,255,255,0.95)', color:'#333'});

                if (adminRoles.includes(name.toLowerCase()) && pass === "vip2026") {
                    isAdmin = true; currentUser = name; userProgress = 8; 
                    document.getElementById('btnGodModeToggle').style.display = 'block'; 
                    localStorage.setItem('myVaultName', name); localStorage.setItem('myVaultPass', pass);
                    return skipLoginUI();
                }

                db.ref('users/' + name.toLowerCase()).once('value', snap => {
                    let data = snap.val();
                    if(!data) { 
                        data = { password: pass, progress: 1, score: 0, coins: 200, reqQ: 10, solvedQ: 0, inv: {bomb:0, freeze:0, scare:0, tomato:0, frog:0, ninja:0, shield:0}, cardBg: 'stardust.png', forceBorder: '', online: true, mistakes: 0, name: name };
                        db.ref('users/' + name.toLowerCase()).set(data);
                        currentUser = name; userProgress = 1; userScore = 0; userCoins = 200; inv = data.inv;
                        localStorage.setItem('myVaultName', name); localStorage.setItem('myVaultPass', pass);
                        skipLoginUI();
                        Swal.fire({title: 'Chào mừng nàng thơ!', text: 'Tặng cậu 200 Xu làm vốn khởi nghiệp nè 🎁', icon: 'success'});
                    } else { 
                        if(data.password === pass) {
                            db.ref('users/' + name.toLowerCase()).update({ online: true, forceKick: false });
                            currentUser = name; userProgress = data.progress || 1; userScore = data.score || 0; 
                            userCoins = data.coins || 0; inv = data.inv || {bomb:0, freeze:0, scare:0, tomato:0, frog:0, ninja:0, shield:0};
                            localStorage.setItem('myVaultName', name); localStorage.setItem('myVaultPass', pass);
                            skipLoginUI();
                        } else { Swal.fire({title:'Sai Mật Khẩu!', text:'Tên này đã được đăng ký!', icon:'error', background:'rgba(255,255,255,0.95)', color:'#333'}); }
                    }
                });
            } catch(e) { console.error("Login Error: ", e); }
        }

        function skipLoginUI() {
            clearInterval(slideInterval); document.getElementById('loginBackgrounds').style.display = 'none'; document.getElementById('loginScreen').style.display = 'none';
            document.body.classList.add('dashboard-active'); 
            document.getElementById('welcomeText').innerText = `Xin chào, ${currentUser} 🌸`; updateHubUI(); bgMusic.volume = document.getElementById('volBgm').value; bgMusic.play().catch(()=>{});
            
            document.getElementById('globalStatsContainer').style.display = 'flex'; document.getElementById('globalUserStats').style.display = 'block'; document.getElementById('dashboardScreen').style.display = 'flex'; 
            document.getElementById('btnOpenMenu').style.display = 'block'; document.getElementById('btnChatToggle').style.display = 'flex';
            if(isAdmin) document.getElementById('btnGodModeToggle').style.display = 'block';

            initRealtimeListeners(); pushFeed(`<b>${currentUser}</b> vừa bước vào Sảnh!`, '👋');
            spawnCoinBubbles(); 
        }

        function logout() { if(!isAdmin && currentUser) { db.ref('users/' + currentUser.toLowerCase()).update({ online: false }); } localStorage.removeItem('myVaultName'); localStorage.removeItem('myAvatar'); location.reload(); }
        function changeName() { Swal.fire({ title: 'Đổi tên', input: 'text', inputValue: currentUser, showCancelButton: true, confirmButtonColor: '#ff7eb3', background:'#fff', color:'#333' }).then((r) => { if (r.value && r.value.trim() !== "") { let oldName = currentUser.toLowerCase(); currentUser = r.value.trim(); localStorage.setItem('myVaultName', currentUser); db.ref('users/' + oldName).once('value', snap => { let oldData = snap.val(); oldData.name = currentUser; oldData.online = true; db.ref('users/' + currentUser.toLowerCase()).set(oldData); db.ref('users/' + oldName).remove(); location.reload(); }); } }); }

        function spawnCoinBubbles() {
            setInterval(() => {
                if(document.getElementById('dashboardScreen').style.display === 'none') return;
                const bubble = document.createElement('div'); bubble.className = 'coin-bubble'; bubble.innerText = '🫧';
                bubble.style.left = Math.random() * 90 + 'vw';
                bubble.onclick = function() {
                    playSfx('sfxMatch'); let bonus = Math.random() < 0.5 ? 10 : 20;
                    if(!isAdmin) { userCoins += bonus; db.ref('users/' + currentUser.toLowerCase()).update({ coins: userCoins }); document.getElementById('myGlobalCoins').innerText = userCoins.toLocaleString(); }
                    showToast(`Bóp bóng nổ: +${bonus} Xu!`, '🪙'); this.remove();
                };
                document.body.appendChild(bubble); setTimeout(() => { if(bubble.parentElement) bubble.remove(); }, 8000);
            }, Math.random() * 60000 + 120000); 
        }

        // ========================================================
        // 5. CỬA HÀNG (SHOP)
        // ========================================================
        function openShop() {
            playSfx('sfxClick'); document.getElementById('shopCoins').innerText = userCoins.toLocaleString(); document.getElementById('inv_tomato').innerText = inv.tomato || 0; document.getElementById('inv_bomb').innerText = inv.bomb || 0; document.getElementById('inv_shield').innerText = inv.shield || 0; document.getElementById('inv_scare').innerText = inv.scare || 0; document.getElementById('inv_frog').innerText = inv.frog || 0; document.getElementById('inv_ninja').innerText = inv.ninja || 0; document.getElementById('shopModal').style.display = 'flex';
        }

        window.buyItem = function(itemType, price) {
            playSfx('sfxClick'); if(userCoins < price && !isAdmin) return showToast('Không đủ xu nha!', '❌');
            if(!isAdmin) {
                userCoins -= price; inv[itemType] = (inv[itemType] || 0) + 1; db.ref('users/' + currentUser.toLowerCase()).update({ coins: userCoins, inv: inv });
                document.getElementById('shopCoins').innerText = userCoins.toLocaleString(); document.getElementById('myGlobalCoins').innerText = userCoins.toLocaleString(); document.getElementById('inv_' + itemType).innerText = inv[itemType]; playSfx('sfxMatch'); showToast(`Đã mua thành công!`, '🛍️');
            } else { showToast('Admin mua đồ free!', '😎'); }
        }

        window.buyCardBg = function() {
            playSfx('sfxClick'); if(userCoins < 300 && !isAdmin) return showToast('Cần 300 Xu để quay nền!', '❌');
            const bgs = ['cubes.png', 'diagmonds-light.png', 'food.png', 'skulls.png', 'starring.png', 'tic-tac-toe.png']; let randomBg = bgs[Math.floor(Math.random() * bgs.length)];
            if(!isAdmin) { userCoins -= 300; db.ref('users/' + currentUser.toLowerCase()).update({ coins: userCoins, cardBg: randomBg }); document.getElementById('shopCoins').innerText = userCoins.toLocaleString(); document.getElementById('myGlobalCoins').innerText = userCoins.toLocaleString(); }
            Swal.fire({title:'Quay Ra Nền Mới!', text:'Cậu đã nhận được 1 mẫu nền thẻ mới. Hãy vào mục Thẻ Kỷ Niệm để xem nhé!', icon:'success', confirmButtonColor:'#ff4757'});
        }

        // ========================================================
        // 6. ADMIN GOD MODE V2
        // ========================================================
        window.toggleAdminStaticBg = function() {
            if(document.body.classList.contains('static-bg')) { 
                db.ref('globalSettings/staticBg').set(false);
                showToast('Đã BẬT hiệu ứng động', '✨');
            } else { 
                db.ref('globalSettings/staticBg').set(true);
                showToast('Đã TẮT hiệu ứng động (Màu hồng)', '❄️'); 
            }
        }

        function updateGodModeDropdowns() {
            if(!isAdmin) return;
            let opts = Object.keys(usersData).filter(u => !adminRoles.includes(u)).map(u => `<option value="${u}">🌸 ${usersData[u].name || u} (P${usersData[u].progress})</option>`).join('');
            document.getElementById('skipTarget').innerHTML = opts || '<option disabled>Trống</option>';
            document.getElementById('resetTarget').innerHTML = opts || '<option disabled>Trống</option>';
            document.getElementById('titleTarget').innerHTML = opts || '<option disabled>Trống</option>';
            document.getElementById('adminActionTarget').innerHTML = opts || '<option disabled>Trống</option>';
        }

        window.adminEditMoney = function(amount) { let target = document.getElementById('adminActionTarget').value; if(!target) return; let curCoins = usersData[target].coins || 0; db.ref('users/' + target).update({ coins: Math.max(0, curCoins + amount) }); showToast(`Đã ${amount > 0 ? 'bơm' : 'trừ'} ${Math.abs(amount)} Xu của ${usersData[target].name}`, '💰'); }
        window.adminEditScore = function(amount) { let target = document.getElementById('adminActionTarget').value; if(!target) return; let curScore = usersData[target].score || 0; db.ref('users/' + target).update({ score: Math.max(0, curScore + amount) }); showToast(`Đã ${amount > 0 ? 'bơm' : 'trừ'} ${Math.abs(amount)} Điểm của ${usersData[target].name}`, '🌟'); }
        window.adminForceKick = function() { let target = document.getElementById('adminActionTarget').value; if(!target) return; db.ref('users/' + target).update({ forceKick: true }); showToast(`Đã đá ${usersData[target].name} về sảnh!`, '👢'); }
        window.adminJumpScare = function() { let target = document.getElementById('adminActionTarget').value; if(!target) return; db.ref('attacks').push({ target: target, attacker: 'Admin', type: 'scare', time: Date.now() }); showToast(`Đã thả ma hù ${usersData[target].name}!`, '👻'); }
        window.adminTsunami = function(type) { Swal.fire({title:'Xác nhận?', text:'Hành động này sẽ tấn công MỌI NGƯỜI đang online (Bỏ qua khiên)!', icon:'warning', showCancelButton:true}).then(r=>{ if(r.isConfirmed) { db.ref('admin_events').push({ type: type, time: Date.now() }); showToast('Đã thi triển Đại Hồng Thủy!', '🌊'); } }); }
        window.assignCustomTitle = function() { let target = document.getElementById('titleTarget').value; if(!target) return; let titleVal = document.getElementById('titleSelect').value; if(titleVal === 'VIEN_KIM_CUONG' || titleVal === 'VIEN_VANG') { db.ref('users/' + target).update({ forceBorder: titleVal }); return showToast(`Đã ép viền cho ${usersData[target].name}`, '✨'); } let tSplit = titleVal.split('|'); let newTitle = { icon: tSplit[0], name: tSplit[1], class: tSplit[2] }; db.ref('users/' + target + '/customTitles').once('value', snap => { let titles = snap.val() || []; if(!titles.some(t => t.name === newTitle.name)) { titles.push(newTitle); db.ref('users/' + target + '/customTitles').set(titles); showToast(`Đã phong hiệu!`, '👑'); } }); }
        window.clearCustomTitle = function() { let target = document.getElementById('titleTarget').value; if(!target) return; db.ref('users/' + target + '/customTitles').remove(); db.ref('users/' + target + '/forceBorder').remove(); showToast(`Đã tước toàn bộ danh hiệu & viền!`, '🗑️'); }

        function viewAdminDashboard() {
            playSfx('sfxClick'); let html = `<div style="max-height: 400px; overflow-y:auto;"><table style="width:100%; text-align:left; border-collapse: collapse; font-size: 14px;"><tr style="border-bottom: 2px solid #ff758c; color: #ff4757; position:sticky; top:0; background:#fff; z-index:2;"><th style="padding:10px 0;">Tên</th><th>P.</th><th>Xu</th><th>Kho Đồ</th></tr>`;
            for(let key in usersData) { if(adminRoles.includes(key)) continue; let u = usersData[key]; let i = u.inv || {}; let invStr = `🍅${i.tomato||0} 💣${i.bomb||0} 🛡️${i.shield||0} 🥷${i.ninja||0} 👻${i.scare||0} 🐸${i.frog||0}`; html += `<tr style="border-bottom: 1px solid #eee;"><td style="padding: 10px 0; font-weight:bold; color: #333;">${u.name || key}</td><td>${u.progress}</td><td style="color:#f1c40f; font-weight:bold;">${u.coins||0}</td><td style="font-size:12px; line-height:1.5;">${invStr}</td></tr>`; } html += `</table></div>`;
            Swal.fire({ title: '📊 Bảng Tướng', html: html, width: '650px', confirmButtonText: 'Đóng', confirmButtonColor: '#ff758c' });
        }

        function adminSkipPlayer() {
            let target = document.getElementById('skipTarget').value; let targetPhase = parseInt(document.getElementById('skipPhaseSelect').value);
            if(!target) return; db.ref('users/' + target).update({ progress: targetPhase }); showToast(`Đã bế ${usersData[target].name || target} tới P${targetPhase}!`, '🚁');
        }
        function adminSkipAllPlayers() {
            let targetPhase = parseInt(document.getElementById('skipPhaseSelect').value);
            Swal.fire({title:'BẾ TẤT CẢ?', text:`Đưa mọi người tới Phase ${targetPhase}?`, icon:'warning', showCancelButton:true}).then(r => {
                if(r.isConfirmed) {
                    for(let key in usersData) { if(!adminRoles.includes(key)) db.ref('users/' + key).update({ progress: targetPhase }); }
                    showToast(`Đã bế TOÀN TRƯỜNG tới P${targetPhase}!`, '🚁'); pushFeed(`Admin vừa điều trực thăng bế tất cả tới Phase ${targetPhase}!`, '🚀');
                }
            });
        }
        function resetPlayerP2() { let t = document.getElementById('resetTarget').value; if(!t) return; db.ref('users/' + t).update({ progress: 2, mistakes: 0 }); showToast('Đã Reset P2!', '🔄'); }
        function toggleGlobalLock() { let newState = globalGameStatus === 'open' ? 'locked' : 'open'; db.ref('globalStatus').set(newState); pushFeed(`Admin vừa ${newState === 'locked' ? 'khóa' : 'mở'} Server!`, '🚨'); }
        function resetDatabase() { Swal.fire({ title: 'XÓA TOÀN BỘ SERVER?', text: 'Mất trắng dữ liệu nhé!', icon: 'warning', showCancelButton: true, confirmButtonColor: '#e74c3c' }).then((r) => { if (r.isConfirmed) { db.ref('/').remove(); location.reload(); } }); }


        // ========================================================
        // 7. REALTIME LISTENERS & TÍNH RANK VƯỢT MẶT
        // ========================================================
        function initRealtimeListeners() {
            db.ref(".info/serverTimeOffset").on("value", function(snap) { serverTimeOffset = snap.val() || 0; });
            
            // Đồng bộ Admin tắt nền
            db.ref('globalSettings/staticBg').on('value', snap => {
                if(snap.val() === true) { document.body.classList.add('static-bg'); } 
                else { document.body.classList.remove('static-bg'); }
            });

            db.ref('globalStatus').on('value', snap => {
                globalGameStatus = snap.val() || 'open';
                document.getElementById('globalLockWarning').style.display = globalGameStatus === 'locked' ? 'block' : 'none';
                if (globalGameStatus === 'locked' && !isAdmin && document.querySelector('.game-view[style*="display: flex"]')) { backToHub(); }
            });

            db.ref('live_feed').limitToLast(1).on('child_added', snap => { 
                let f = snap.val(); if(f.time > lastFeedTime) { lastFeedTime = f.time; showToast(f.text, f.icon); } 
            });

            db.ref('chat_global').limitToLast(20).on('child_added', snap => {
                let c = snap.val(); let isMe = c.sender.toLowerCase() === currentUser.toLowerCase();
                let msgDiv = document.createElement('div'); msgDiv.className = `chat-msg ${isMe ? 'me' : ''}`; 
                // Cập nhật giao diện có Avatar và Tên vàng
                let senderAvatar = c.avatar || '🌸';
                msgDiv.innerHTML = isMe ? c.text : `<span class="chat-sender">${senderAvatar} ${c.sender}</span>${c.text}`;
                
                let box = document.getElementById('chatMessages'); box.appendChild(msgDiv); box.scrollTop = box.scrollHeight;
                if(!isMe && c.time > Date.now() - 5000) { showToast(`<b>${c.sender}:</b> ${c.text}`, '💬'); }
            });

            db.ref('admin_events').limitToLast(1).on('child_added', snap => {
                if(isAdmin) return; let ev = snap.val();
                if(ev.time > Date.now() - 5000) { if(ev.type === 'tomato') triggerTomatoSplat(); if(ev.type === 'scare') triggerNgocMai(); }
            });

            db.ref('users').on('value', snap => {
                usersData = snap.val() || {}; 
                
                if (!isAdmin && currentUser && usersData[currentUser.toLowerCase()]) {
                    let d = usersData[currentUser.toLowerCase()]; 
                    userScore = d.score || 0; userCoins = d.coins || 0; inv = d.inv || {bomb:0, freeze:0, scare:0, tomato:0, frog:0, ninja:0, shield:0};
                    document.getElementById('myGlobalCoins').innerText = userCoins.toLocaleString();
                    myFreezeTime = d.freezeUntil || 0; myShieldUntil = d.shieldUntil || 0;

                    let pChar = document.getElementById('playerChar'); let pChar2 = document.getElementById('playerChar2');
                    if(myFreezeTime > Date.now()) {
                        if(pChar) { pChar.classList.add('frozen'); setTimeout(() => pChar.classList.remove('frozen'), myFreezeTime - Date.now()); }
                        if(pChar2) { pChar2.classList.add('frozen'); setTimeout(() => pChar2.classList.remove('frozen'), myFreezeTime - Date.now()); }
                    }
                    if(myShieldUntil > Date.now()) {
                        if(pChar) { pChar.classList.add('shield-active'); setTimeout(() => pChar.classList.remove('shield-active'), myShieldUntil - Date.now()); }
                        if(pChar2) { pChar2.classList.add('shield-active'); setTimeout(() => pChar2.classList.remove('shield-active'), myShieldUntil - Date.now()); }
                    }

                    if(d.forceKick) { db.ref('users/' + currentUser.toLowerCase()).update({ forceKick: false }); backToHub(); Swal.fire('Oops', 'Bạn đã bị Admin triệu hồi về sảnh!', 'info'); }

                    if(d.progress < userProgress) { 
                        userProgress = d.progress; updateHubUI();
                        if(document.querySelector('.game-view[style*="display: flex"]') && document.getElementById('phase1Screen').style.display !== 'flex') { 
                            backToHub(); Swal.fire({title:'🚨', text:'Tiến trình đã bị Admin Reset!', icon:'warning'}); 
                        }
                    } else { userProgress = d.progress; updateHubUI(); }
                } 
                renderOnlineList(); updateGodModeDropdowns(); 

                // TÍNH RANK & THÔNG BÁO VƯỢT MẶT
                let scores = [];
                for(let key in usersData) { if(!adminRoles.includes(key)) { scores.push({ id: key, name: usersData[key].name || key, score: usersData[key].score || 0 }); } }
                scores.sort((a,b) => b.score - a.score); 
                document.getElementById('lbContent').innerHTML = scores.length === 0 ? "<p>Chưa có ai.</p>" : 
                    scores.slice(0,5).map((s,i) => `<div class="list-item"><span>${i===0?'👑':`#${i+1}`} ${s.name}</span><span style="color:#ffdf00; text-shadow: 0 1px 3px rgba(0,0,0,0.5);">${(s.score||0).toLocaleString()} pts</span></div>`).join('');
                
                if(!isAdmin && currentUser) {
                    let currentRankIndex = scores.findIndex(s => s.id === currentUser.toLowerCase());
                    let currentRank = currentRankIndex + 1;
                    
                    document.getElementById('myGlobalScore').innerText = userScore.toLocaleString();
                    document.getElementById('myGlobalRank').innerText = currentRank > 0 ? `#${currentRank}` : '--';
                    
                    if (previousRank !== null && currentRank > 0 && currentRank < previousRank) {
                        if(currentRankIndex + 1 < scores.length) {
                            let passedUser = scores[currentRankIndex + 1].name; 
                            if(passedUser) {
                                showToast(`🔥 Bạn vừa đá bay ${passedUser} để lên Top ${currentRank}!`, '🚀');
                                pushFeed(`🔥 <b>${currentUser}</b> vừa vượt mặt <b>${passedUser}</b> chiếm Top ${currentRank}!`, '🚀');
                            }
                        }
                    }
                    if(currentRank > 0) previousRank = currentRank;
                }
            });

            db.ref('attacks').limitToLast(1).on('child_added', snap => {
                let latest = snap.val();
                if(latest.target.toLowerCase() === currentUser.toLowerCase() && latest.time > lastAttackTime) {
                    lastAttackTime = Date.now();
                    let hasShield = false;
                    db.ref('users/' + currentUser.toLowerCase()).once('value', userSnap => {
                        let userData = userSnap.val() || {};
                        if(userData.shieldData && userData.shieldData.active && userData.shieldData.count < 5) {
                            hasShield = true;
                            if(latest.type === 'frog' || latest.type === 'tomato') {
                                userData.shieldData.count = (userData.shieldData.count || 0) + 1;
                                db.ref('users/' + currentUser.toLowerCase()).update({ shieldData: userData.shieldData });
                                db.ref('live_feed').push({ text: `🛡️ Khiên của <b>${currentUser}</b> vừa cản đòn ${latest.type === 'frog' ? 'ếch 🐸' : 'cà chua 🍅'} từ ${latest.attacker}! (${userData.shieldData.count}/5)`, icon: '✨', time: Date.now() });
                                showToast(`Khiên chặn (${userData.shieldData.count}/5)`, '🛡️');
                                return;
                            }
                        }
                        if(latest.type === 'scare') { triggerNgocMai(); } 
                        else if(latest.type === 'frog') { playSfx('sfxError'); if(typeof triggerFrogRain === 'function') triggerFrogRain(); } 
                        else if (latest.type === 'bomb') { playSfx('sfxError'); userScore -= latest.damage || 100; if(userScore < 0) userScore = 0; db.ref('users/' + currentUser.toLowerCase()).update({ score: userScore }); Swal.fire({ title: '💥 BÁO ĐỘNG!', html: `Bị <b>${latest.attacker}</b> ném bom!<br>Mất ${latest.damage || 100} điểm!`, icon: 'warning'}); }
                        else if(latest.type === 'tomato') { triggerTomatoSplat(); showToast(`Bị ${latest.attacker} ném cà chua!`, '🍅'); }
                        else if(latest.type === 'p5_ninja' && p5_isGameRunning) { playSfx('sfxError'); p5_score -= 100; if(p5_score < 0) p5_score = 0; document.getElementById('p5Score').innerText = p5_score; db.ref('users/' + currentUser.toLowerCase()).update({ p5_score: p5_score, score: userScore + p5_score }); showToast(`Bị ${latest.attacker} cướp mất 100 điểm!`, '🥷'); }
                        else if(latest.type === 'p5_swap' && p5_isGameRunning) { playSfx('sfxJumpscare'); p5_score = latest.newScore; document.getElementById('p5Score').innerText = p5_score; db.ref('users/' + currentUser.toLowerCase()).update({ p5_score: p5_score, score: userScore + p5_score }); Swal.fire({title:'Ối dồi ôi! 🔄', text:`Cậu vừa đổi điểm với ${latest.attacker}!`, icon:'warning'}); }
                    });
                }
            });

            db.ref('drawing/strokes').on('child_added', snap => { if(typeof window.drawStroke === 'function') window.drawStroke(snap.val()); });
            db.ref('drawing/clear').on('value', snap => { const cvs = document.getElementById('drawCanvas'); if(snap.val() && cvs) cvs.getContext('2d').clearRect(0, 0, cvs.width, cvs.height); });
            
            // Lắng nghe Phase 3 Guessers Realtime
            db.ref('game3_winners').on('value', snap => {
                let w = snap.val() || {}; let count = Object.keys(w).length;
                window.p3CurrentWinnerCount = count;
            });

            // --- LẮNG NGHE PHASE 7 BINGO SERVER ---
            db.ref('bingo_winners').on('value', snap => {
                let winners = snap.val() || {}; 
                let count = Object.keys(winners).length;
                let countEl = document.getElementById('p7WinnerCount');
                if(countEl) countEl.innerText = count;
                
                // Giao diện Admin duyệt giải
                if(isAdmin) { 
                    let htmlList = '';
                    Object.keys(winners).forEach((key, index) => {
                        let w = winners[key];
                        let status = w.claimed ? '<span style="color:#2ecc71;">(Đã Duyệt)</span>' : `<button onclick="approveBingo('${key}', '${w.name}')" style="background:#2ecc71; color:white; border:none; padding:5px 10px; border-radius:10px; cursor:pointer;">Duyệt 200đ</button>`;
                        htmlList += `<div style="display:flex; justify-content:space-between; align-items:center; background:#fff; padding:10px; border-radius:10px; border:1px solid #ddd;"><span>${index+1}. ${w.name}</span> ${status}</div>`;
                    });
                    document.getElementById('p7AdminWinnerList').innerHTML = htmlList || 'Chưa có ai Bingo...';
                }
                
                // Khóa người chơi nếu đủ 5
                if(count >= 5 && typeof isBingoClaimed !== 'undefined' && !isBingoClaimed) { 
                    isBingoClaimed = true; 
                    if(document.getElementById('btnBingoCall')) document.getElementById('btnBingoCall').style.display = 'none'; 
                }
            });

            // --- LẮNG NGHE PHASE 8 KAHOOT SYNC ---
            db.ref('phase8_sync').on('value', snap => {
                let s = snap.val(); if(!s) return;
                // Ép người chơi vào P8 nếu admin kích hoạt
                if(!isAdmin && s.active) {
                    if(document.getElementById('phase8Screen').style.display !== 'flex') openPhase(8);
                    if(typeof handleP8ClientSync === 'function') handleP8ClientSync(s);
                }
            });
        }

        // TÁCH HÀM HIỆU ỨNG ĐỂ DÙNG CHUNG
        function triggerTomatoSplat() {
            playSfx('sfxError');
            const splat = document.getElementById('tomatoSplat'); const ui = document.body; const gameArea = document.getElementById('p5GameArea');
            if(splat) { splat.style.display = 'flex'; ui.classList.add('tomato-blurred'); setTimeout(() => { splat.style.display = 'none'; ui.classList.remove('tomato-blurred'); }, 3000); }
            if(gameArea && document.getElementById('phase5Screen').style.display === 'flex') { gameArea.style.filter = "blur(5px) sepia(50%) hue-rotate(300deg)"; setTimeout(() => { gameArea.style.filter = "none"; }, 2000); }
        }
        function triggerNgocMai() { playSfx('sfxJumpscare'); let nm = document.getElementById('ngocMaiOverlay'); if(nm) { nm.style.display = 'block'; setTimeout(() => nm.style.display = 'none', 3000); } }
        function triggerGiaHuy() { playSfx('sfxJumpscare'); let text = document.getElementById('jumpText'); text.innerText = "BẠN ĐÃ BỊ GIA HUY HÙ DỌA (-5đ)"; document.getElementById('jumpscareOverlay').style.backgroundImage = "url('https://i.postimg.cc/bN61K7J9/image-removebg-preview.png')"; document.getElementById('jumpscareOverlay').style.display = 'block'; setTimeout(() => document.getElementById('jumpscareOverlay').style.display = 'none', 3000); if(!isAdmin) { userScore -= 5; db.ref('users/' + currentUser.toLowerCase()).update({ score: userScore }); } }
        function triggerYeuTinh() { playSfx('sfxWin'); let text = document.getElementById('jumpText'); text.innerText = "YÊU TINH BAN PHƯỚC (+100 Xu)"; document.getElementById('jumpscareOverlay').style.backgroundImage = "url('https://i.postimg.cc/BZpFKrx9/image-removebg-preview-(1).png')"; document.getElementById('jumpscareOverlay').style.display = 'block'; setTimeout(() => document.getElementById('jumpscareOverlay').style.display = 'none', 3000); if(!isAdmin) { userCoins += 100; db.ref('users/' + currentUser.toLowerCase()).update({ coins: userCoins }); document.getElementById('myGlobalCoins').innerText = userCoins.toLocaleString(); } }
        function triggerMama() { playSfx('sfxWin'); let text = document.getElementById('jumpText'); text.innerText = "CÔ HẢO MAMA CHÚC PHÚC (x2 TRONG 15s)"; document.getElementById('mamaOverlay').style.display = 'block'; setTimeout(() => document.getElementById('mamaOverlay').style.display = 'none', 2000); }

        function getUserTitles(usernameLower) {
            let t = []; let d = usersData[usernameLower] || {};
            // Easter Eggs Lớp 11AV3
            if(usernameLower === 'phạm võ việt anh') t.push({icon: "🐹", name: "Baby Jerry Lớp Trưởng", class: "gold"});
            if(usernameLower === 'trần thị hảo') t.push({icon: "👩‍🏫", name: "Cô Hảo Mama", class: "gold"});
            
            if (d.customTitles) { d.customTitles.forEach(ct => t.push(ct)); }
            if (t.length === 0) t.push({icon: "🌸", name: "Nàng Thơ", class: ""});
            return t;
        }

        function renderOnlineList() {
            let html = "";
            for(let key in usersData) {
                let u = usersData[key];
                if(u.online && !adminRoles.includes(key)) {
                    let userTitles = getUserTitles(key); let badgesHtml = userTitles.map(title => `<span class="badge" title="${title.name}">${title.icon}</span>`).join('');
                    html += `<div class="list-item"><span>🌸 ${u.name || key} ${badgesHtml}</span><span style="color:#2ecc71; font-size:13px; font-weight:900;">● Online</span></div>`;
                }
            }
            document.getElementById('onlineList').innerHTML = html || "<p style='color:#666; font-weight:700; text-align:center;'>Đang vắng vẻ...</p>";
        }

        // ========================================================
        // 8. HUB & ID CARD CÁ NHÂN HÓA
        // ========================================================
        window.openIdCard = function() {
            playSfx('sfxClick'); 
            let elName = document.getElementById('cardName'); if (elName) elName.innerText = currentUser;
            let myTitles = getUserTitles(currentUser.toLowerCase());
            let elTitles = document.getElementById('cardTitles'); if (elTitles) elTitles.innerHTML = myTitles.map(t => `<div class="title-tag ${t.class}">${t.icon} ${t.name}</div>`).join('');
            
            const modal = document.getElementById('idCardModal'); const card = document.getElementById('studentIdCard');
            if (modal && card) { 
                // Render Nền Custom
                let d = usersData[currentUser.toLowerCase()] || {};
                let bgPattern = d.cardBg || 'stardust.png';
                document.getElementById('idCardBg').style.background = `url('https://www.transparenttextures.com/patterns/${bgPattern}')`;
                
                // Render Viền Rank
                card.className = 'student-id-card'; // reset viền
                let myRank = parseInt(document.getElementById('myGlobalRank').innerText.replace('#','')) || 99;
                
                if(d.forceBorder === 'VIEN_KIM_CUONG' || myRank === 1) card.classList.add('diamond-border');
                else if(d.forceBorder === 'VIEN_VANG' || myRank <= 3) card.classList.add('gold-border');

                modal.style.display = 'flex'; setTimeout(() => card.classList.add('show'), 10); 
            }
        }

        window.closeIdCard = function() { 
            playSfx('sfxClick'); const card = document.getElementById('studentIdCard'); if(card) card.classList.remove('show'); 
            setTimeout(() => { const modal = document.getElementById('idCardModal'); if(modal) modal.style.display = 'none'; }, 400); 
        }
        
        function shareCard() { playSfx('sfxClick'); Swal.fire({ title: 'Khoe thẻ lên Story nào! 📸', html: 'Cậu hãy <b>Chụp ảnh màn hình</b> tấm thẻ kỷ niệm cực xinh này và chia sẻ lên Story Instagram nhé!<br>Nhớ ghi chú tâm tư vào thẻ nha ✨', icon: 'info', confirmButtonColor: '#ff7eb3' }); }
        function handlePhotoUpload(event) {
            const file = event.target.files[0];
            if (file) {
                const reader = new FileReader();
                reader.onload = function(e) {
                    const imgPreview = document.getElementById('photoPreview'); imgPreview.src = e.target.result; imgPreview.style.display = 'block';
                    document.getElementById('photoHint').style.display = 'none'; document.getElementById('photoDropZone').style.border = 'none';
                }
                reader.readAsDataURL(file);
            }
        }
        const dropZone = document.getElementById('photoDropZone');
        dropZone.addEventListener('dragover', (e) => { e.preventDefault(); dropZone.style.background = 'rgba(255,117,140,0.4)'; });
        dropZone.addEventListener('dragleave', (e) => { e.preventDefault(); dropZone.style.background = 'rgba(255,117,140,0.1)'; });
        dropZone.addEventListener('drop', (e) => { e.preventDefault(); dropZone.style.background = 'rgba(255,117,140,0.1)'; if (e.dataTransfer.files.length) { document.getElementById('photoUpload').files = e.dataTransfer.files; handlePhotoUpload({target: {files: e.dataTransfer.files}}); } });

        // ========================================================
        // 9. GAME 1 & GAME 2
        // ========================================================
        let flippedCards = [], matchedPairs = 0, totalFlips = 0, totalSeconds = 0, timerInterval;
        const all22Pairs = [ [ {id: 1, content: 'Góc sân LQD'}, {id: 1, content: 'Kỷ niệm'} ], [ {id: 2, content: 'PECY'}, {id: 2, content: 'Dance'} ], [ {id: 3, content: 'NEC'}, {id: 3, content: 'Học bá'} ], [ {id: 4, content: 'Trà sữa'}, {id: 4, content: 'Ngon'} ], [ {id: 5, content: 'Thanh Xuân'}, {id: 5, content: 'Rực rỡ'} ], [ {id: 6, content: 'Căn Tin'}, {id: 6, content: 'Đói Bụng'} ], [ {id: 7, content: 'Sân Bóng'}, {id: 7, content: 'Nắng Nóng'} ], [ {id: 8, content: 'Giám Thị'}, {id: 8, content: 'Bắt Bẻ'} ], [ {id: 9, content: 'Kiểm Tra'}, {id: 9, content: 'Đề Khó'} ], [ {id: 10, content: 'Lớp Mình'}, {id: 10, content: 'Mãi Đỉnh'} ], [ {id: 11, content: 'Thầy Cô'}, {id: 11, content: 'Đáng Kính'} ] ];

        function startPhase1() {
            document.getElementById('phase1Screen').style.display = 'flex'; totalFlips = 0; totalSeconds = 0; matchedPairs = 0; document.getElementById('flips').innerText = totalFlips;
            let deck = []; [...all22Pairs].sort(() => Math.random() - 0.5).slice(0, 11).forEach(p => { deck.push(p[0]); deck.push(p[1]); }); deck.sort(() => Math.random() - 0.5);
            const grid = document.getElementById('gameGrid'); grid.innerHTML = '';
            deck.forEach((data) => {
                const card = document.createElement('div'); card.classList.add('card'); card.dataset.id = data.id;
                card.innerHTML = `<div class="card-face card-front">💌</div><div class="card-face card-back" style="color:#ff758c;">${data.content}</div>`;
                card.addEventListener('click', () => {
                    if (flippedCards.length >= 2 || card.classList.contains('flipped') || card.classList.contains('matched')) return;
                    card.classList.add('flipped'); flippedCards.push(card); playSfx('sfxFlip');
                    
                    if(!isAdmin) {
                        let rand = Math.random();
                        if (rand < 0.15) { triggerNgocMai(); userCoins+=5; db.ref('users/' + currentUser.toLowerCase()).update({coins: userCoins}); showToast('Bị Ngọc Mai hù (+5 Xu)', '👻'); document.getElementById('myGlobalCoins').innerText = userCoins; }
                        else if (rand < 0.30) { triggerGiaHuy(); showToast('Bị GIA HUY hù (-5đ)', '💀'); }
                        else if (rand < 0.40) { triggerYeuTinh(); showToast('YÊU TINH bắt (+100 Xu)', '💰'); }
                    }

                    if (flippedCards.length === 2) { 
                        totalFlips++; document.getElementById('flips').innerText = totalFlips; const [c1, c2] = flippedCards;
                        if (c1.dataset.id === c2.dataset.id) {
                            matchedPairs++; playSfx('sfxMatch'); 
                            if(!isAdmin){ userScore+=10; db.ref('users/' + currentUser.toLowerCase()).update({score: userScore}); document.getElementById('myGlobalScore').innerText = userScore; } // Realtime điểm P1
                            setTimeout(() => { c1.classList.add('matched'); c2.classList.add('matched'); flippedCards = []; if (matchedPairs === 11) winPhase1(); }, 600);
                        } else { setTimeout(() => { c1.classList.remove('flipped'); c2.classList.remove('flipped'); flippedCards = []; }, 800); }
                    }
                }); grid.appendChild(card);
            });
            timerInterval = setInterval(() => { totalSeconds++; document.getElementById('timer').innerText = totalSeconds; }, 1000);
        }

        function winPhase1() {
            clearInterval(timerInterval); playSfx('sfxWin'); confetti();
            let p1Score = Math.floor(100000 / (totalSeconds + (totalFlips * 2))); let rewardCoins = totalSeconds <= 40 ? 100 : 0; 
            if(!isAdmin) {
                db.ref('users/' + currentUser.toLowerCase()).once('value', snap => { 
                    let d = snap.val(); db.ref('users/' + currentUser.toLowerCase()).update({ score: (d.score || 0) + p1Score, coins: (d.coins || 0) + rewardCoins });
                });
                if (userProgress < 2) { userProgress = 2; db.ref('users/' + currentUser.toLowerCase()).update({ progress: 2 }); }
            }
            let text = `Bạn nhận được thêm <b>${p1Score} Điểm</b>!<br>Thời gian: ${totalSeconds}s`;
            if(rewardCoins > 0) text += `<br><b style="color:#f1c40f;">+100 Xu Thưởng Tốc Độ</b>`;
            Swal.fire({ title: 'PHASE 1 CLEAR! 🗝️', html: text, confirmButtonText: 'Tuyệt vời!' }).then(() => showNextPhaseAlert(2));
        }

        let playerX = 20, playerY = 20; const speed = 8; let moveInterval, moveTimer, isQuestionOpen = false, attackCheckInterval, activeQuestions = []; let isPhase2DoneHidden = false;
        const spawnPoints = [ {x: 50, y: 50}, {x: 180, y: 40}, {x: 320, y: 80}, {x: 480, y: 50}, {x: 100, y: 180}, {x: 250, y: 220}, {x: 420, y: 180}, {x: 350, y: 280} ];

        function initPhase2() {
            playerX = 20; playerY = 20; lastAttackTime = Date.now(); isPhase2DoneHidden = false; document.getElementById('playerChar2').innerText = myAvatar;
            if (userProgress < 3 && !isAdmin) {
                let shuffled = [...qBank].sort(() => Math.random() - 0.5).slice(0, 8); activeQuestions = [];
                let wpnIdx = []; while(wpnIdx.length < 2) { let r = Math.floor(Math.random() * 8); if(!wpnIdx.includes(r)) wpnIdx.push(r); }
                for(let i=0; i<8; i++) { let isWeapon = wpnIdx.includes(i); activeQuestions.push({ ...shuffled[i], x: spawnPoints[i].x, y: spawnPoints[i].y, isWeapon: isWeapon, icon: isWeapon ? '🎁' : ['❓','🌸','💌','💀'][Math.floor(Math.random()*4)], active: true }); }
            } else { activeQuestions = []; }
            updatePlayerPos(); renderObstacles();
        }

        function renderObstacles() {
            const container = document.getElementById('obstaclesContainer'); container.innerHTML = '';
            if (userProgress >= 3 && !isPhase2DoneHidden) { 
                container.innerHTML = `<div style="position:absolute; top:50%; left:50%; transform:translate(-50%,-50%); background:rgba(255,255,255,0.95); padding:20px 30px; border-radius:20px; color:#d63031; font-weight:900; font-size:18px; text-align:center; box-shadow:0 10px 25px rgba(0,0,0,0.2); z-index:50; border: 3px solid #ff758c;">🎉 Hoàn thành vòng chơi!<br><span style="font-size:14px; color:#555; font-weight:700;">Tự do dạo chơi.</span><button onclick="isPhase2DoneHidden=true; renderObstacles(); playSfx('sfxClick');" style="position:absolute; top:-10px; right:-10px; background:#ff4757; color:white; border:none; border-radius:50%; width:30px; height:30px; font-weight:bold; font-size:16px;">X</button></div>`; return; 
            }
            activeQuestions.forEach(q => { if (q.active) { const obs = document.createElement('div'); obs.innerHTML = q.icon; obs.style.cssText = `position:absolute; left:${q.x}px; top:${q.y}px; font-size:30px; animation:bounce 1s infinite; filter:drop-shadow(0 5px 5px rgba(0,0,0,0.4)); pointer-events:none;`; container.appendChild(obs); } });
        }

        function createSnakeTrail() {
            const trail = document.createElement('div'); trail.className = 'snake-trail'; trail.innerText = myAvatar;
            trail.style.left = playerX + 'px'; trail.style.top = playerY + 'px'; trail.style.transform = document.getElementById('playerChar2').style.transform;
            document.getElementById('gameMapContainer').appendChild(trail); setTimeout(() => { trail.style.opacity = '0'; setTimeout(() => trail.remove(), 300); }, 100);
        }

        function updatePlayerPos() {
            const player = document.getElementById('playerChar2'); const mapW = document.getElementById('gameMapContainer').offsetWidth || 600; const mapH = 350;
            if (playerX < 0) playerX = 0; if (playerY < 0) playerY = 0; if (playerX > mapW - 45) playerX = mapW - 45; if (playerY > mapH - 45) playerY = mapH - 45;
            player.style.left = playerX + 'px'; player.style.top = playerY + 'px'; if(!isQuestionOpen) checkCollision();
        }

        function checkCollision() {
            let hitQ = activeQuestions.find(q => q.active && Math.abs(playerX - q.x) <= 45 && Math.abs(playerY - q.y) <= 45);
            if (hitQ) {
                isQuestionOpen = true; stopMove(); playSfx('sfxFlip');
                let htmlOpts = `<div style="display:flex; flex-direction:column; gap:10px; margin-top:20px;">`;
                hitQ.opts.forEach((opt, idx) => { htmlOpts += `<button class="btn-primary" style="font-size:16px; padding:12px; animation:none; width:100%; box-sizing:border-box;" onclick="playSfx('sfxClick'); answerQuestion('${hitQ.id}', ${idx}, ${hitQ.ans})">${opt}</button>`; }); htmlOpts += `</div>`;
                Swal.fire({ title: hitQ.isWeapon ? 'Hộp Quà Bí Ẩn 🎁' : hitQ.title, text: hitQ.text, html: `<div style="font-weight:800; color:#333; font-size:18px;">${hitQ.text}</div>` + htmlOpts, showConfirmButton: false, allowOutsideClick: false, background: '#fff', didOpen: (modal) => { modal.style.zIndex = '999999'; }, willClose: () => { isQuestionOpen = false; } });
            }
        }

        function answerQuestion(qId, selectedIdx, correctIdx) {
            const qIndex = activeQuestions.findIndex(q => q.id === qId); const qData = activeQuestions[qIndex];
            if (selectedIdx === correctIdx) {
                playSfx('sfxMatch'); activeQuestions[qIndex].active = false; renderObstacles(); playerY += 20; updatePlayerPos();
                if(qData.isWeapon && !isAdmin) {
                    let randReward = Math.random();
                    if(randReward < 0.33) {
                        inv.bomb++; db.ref('users/' + currentUser.toLowerCase() + '/inv').set(inv);
                        Swal.fire({ title: 'Tuyệt vời!', text: 'Nhận được 1 Quả Bom 💣!', icon: 'success' }).then(() => { isQuestionOpen = false; if (!activeQuestions.some(q => q.active)) winPhase2(); });
                    } else if (randReward < 0.66) {
                        userCoins += 50; db.ref('users/' + currentUser.toLowerCase()).update({ coins: userCoins });
                        Swal.fire({ title: 'May mắn!', text: `Nhận được 50 Xu 🪙!`, icon: 'success' }).then(() => { isQuestionOpen = false; if (!activeQuestions.some(q => q.active)) winPhase2(); });
                    } else {
                        userCoins += 100; db.ref('users/' + currentUser.toLowerCase()).update({ coins: userCoins });
                        Swal.fire({ title: 'May mắn!', text: `Nhận được 100 Xu 🪙!`, icon: 'success' }).then(() => { isQuestionOpen = false; if (!activeQuestions.some(q => q.active)) winPhase2(); });
                    }
                } else { 
                    Swal.fire({ title: 'Chính xác!', text: 'Đã mở!', icon: 'success', timer: 1000, showConfirmButton: false }).then(() => { isQuestionOpen = false; if (!activeQuestions.some(q => q.active)) winPhase2(); }); 
                }
            } else {
                playSfx('sfxError'); 
                if(!isAdmin) { let curM = usersData[currentUser.toLowerCase()] ? usersData[currentUser.toLowerCase()].mistakes || 0 : 0; db.ref('users/' + currentUser.toLowerCase()).update({ mistakes: curM + 1 }); }
                Swal.fire({ title: 'Sai rồi!', text: 'Bản đồ đổi! Bị đuổi về vạch xuất phát.', icon: 'error', confirmButtonColor: '#ff4757', allowOutsideClick: false }).then(() => { playerX = 20; playerY = 20; updatePlayerPos(); renderObstacles(); isQuestionOpen = false; });
            }
        }

        function winPhase2() {
            setTimeout(() => {
                playSfx('sfxWin'); confetti();
                if (!isAdmin) { 
                    db.ref('users/' + currentUser.toLowerCase()).once('value', snap => {
                        let d = snap.val();
                        let mistakes = d.mistakes || 0;
                        let p2Score = Math.max(100, 1000 - (mistakes * 100)); // Gốc 1000, trừ 100 mỗi lỗi.
                        db.ref('users/' + currentUser.toLowerCase()).update({ score: (d.score || 0) + p2Score });
                        if(userProgress < 3) db.ref('users/' + currentUser.toLowerCase()).update({ progress: 3 });
                        
                        pushFeed(`<b>${currentUser}</b> đã vượt Phase 2!`, '🎉');
                        Swal.fire({
                            title: 'Hoàn Thành Xuất Sắc! 🎉',
                            html: `Bạn trả lời sai: <b>${mistakes} lần</b><br>Nhận được: <b>${p2Score} Điểm</b>!`,
                            icon: 'success', showCancelButton: true,
                            confirmButtonText: '🚀 Tới Phase 3', cancelButtonText: '🔙 Về Sảnh', confirmButtonColor: '#2ecc71', allowOutsideClick: false
                        }).then((result) => { if (result.isConfirmed) { openPhase(3); } else { backToHub(); } });
                    });
                } else { showNextPhaseAlert(3); }
            }, 500);
        }

        document.addEventListener('keydown', (e) => {
            if (document.getElementById('phase2Screen').style.display !== 'flex' || isQuestionOpen) return;
            if (['ArrowUp', 'w', 'ArrowDown', 's', 'ArrowLeft', 'a', 'ArrowRight', 'd'].includes(e.key)) {
                e.preventDefault(); document.getElementById('playerChar2').classList.add('walking'); createSnakeTrail();
                clearTimeout(moveTimer); moveTimer = setTimeout(() => document.getElementById('playerChar2').classList.remove('walking'), 150);
                if (['ArrowUp', 'w'].includes(e.key)) playerY -= speed; if (['ArrowDown', 's'].includes(e.key)) playerY += speed; 
                if (['ArrowLeft', 'a'].includes(e.key)) { playerX -= speed; document.getElementById('playerChar2').style.transform = "scaleX(-1)"; }
                if (['ArrowRight', 'd'].includes(e.key)) { playerX += speed; document.getElementById('playerChar2').style.transform = "scaleX(1)"; } updatePlayerPos();
            }
        });
        
        function startMove(dx, dy) { 
            if(isQuestionOpen) return; 
            if(myFreezeTime && Date.now() < myFreezeTime) return showToast("Bị đóng băng rùi!", "❄️");
            const player = document.getElementById('playerChar2'); 
            if (dx === -1) player.style.transform = "scaleX(-1)"; 
            if (dx === 1) player.style.transform = "scaleX(1)"; 
            player.classList.add('walking'); 
            moveInterval = setInterval(() => { createSnakeTrail(); playerX += dx * speed; playerY += dy * speed; updatePlayerPos(); }, 100); 
        }
        function stopMove() { clearInterval(moveInterval); document.getElementById('playerChar2').classList.remove('walking'); }

        // ==========================================
        // KHUNG VŨ KHÍ GỘP CHUNG
        // ==========================================
        function openWeaponArsenal() {
            playSfx('sfxClick');
            if (typeof p5_isGameRunning !== 'undefined') p5_isGameRunning = false;
            clearInterval(p5_spawner); clearInterval(p5_timerInterval);
            let opts = Object.keys(usersData).filter(u => !adminRoles.includes(u) && u !== currentUser.toLowerCase() && usersData[u].online).map(u => `<option value="${u}">🌸 ${usersData[u].name || u}</option>`).join('');
            if(!opts) { if(typeof p5_gameLoop === 'function' && document.getElementById('phase5Screen').style.display === 'flex') { p5_isGameRunning = true; p5_gameLoop(); } if(p5_spawner) resetP5Spawner(); return Swal.fire({title:'Alo!', text:'Trường vắng vẻ, không có ai để ném!', icon:'info'}); }
            
            let htmlButtons = '';
            if(inv.bomb > 0 || isAdmin) htmlButtons += `<button class="btn-primary" style="background: #c0392b; width:100%; box-sizing:border-box;" onclick="executeAttack('bomb')">💣 Ném Bom (Còn ${inv.bomb})</button>`;
            if(inv.tomato > 0 || isAdmin) htmlButtons += `<button class="btn-primary" style="background: #e74c3c; width:100%; box-sizing:border-box;" onclick="executeAttack('tomato')">🍅 Ném Cà Chua (Còn ${inv.tomato})</button>`;
            if(inv.scare > 0 || isAdmin) htmlButtons += `<button class="btn-primary" style="background: #2c3e50; width:100%; box-sizing:border-box;" onclick="executeAttack('scare')">👻 Thả Ma (Còn ${inv.scare})</button>`;
            if(inv.frog > 0 || isAdmin) htmlButtons += `<button class="btn-primary" style="background: #27ae60; width:100%; box-sizing:border-box;" onclick="executeAttack('frog')">🐸 Thả Ếch (Còn ${inv.frog})</button>`;
            if(inv.ninja > 0 || isAdmin) htmlButtons += `<button class="btn-primary" style="background: #8e44ad; width:100%; box-sizing:border-box;" onclick="executeAttack('p5_ninja')">🥷 Cướp Điểm (Còn ${inv.ninja})</button>`;
            if(inv.shield > 0 || isAdmin) htmlButtons += `<button class="btn-primary" style="background: #3498db; width:100%; box-sizing:border-box;" onclick="executeAttack('shield')">🛡️ Bật Khiên Tự Vệ (Còn ${inv.shield})</button>`;
            if(htmlButtons === '') htmlButtons = `<p style="color:red; font-weight:bold;">Kho đồ trống rỗng! Mua thêm ở Cửa hàng.</p>`;

            Swal.fire({
                title: 'Kho Vũ Khí ⚔️',
                html: `<select id="attackTarget" style="padding:10px; width:100%; margin-bottom:15px; border-radius:10px;">${opts}</select><div style="display:flex; flex-direction:column; gap:8px;">${htmlButtons}</div>`,
                showConfirmButton: false, showCloseButton: true,
                willClose: () => { if(typeof p5_gameLoop === 'function' && document.getElementById('phase5Screen').style.display === 'flex') { p5_isGameRunning = true; p5_gameLoop(); resetP5Spawner(); } }
            });
        }

        window.executeAttack = function(type) {
            if(type === 'shield') {
                if(!isAdmin) { inv.shield--; db.ref('users/' + currentUser.toLowerCase() + '/inv').set(inv); }
                let shieldData = { active: true, count: 0, until: Date.now() + (999999999999) };
                db.ref('users/' + currentUser.toLowerCase()).update({ shieldData: shieldData }); Swal.fire('Đã bật khiên!', 'Nhận được 5 lần chặn ếch & cà chua. Hiệu ứng vĩnh viễn!', 'success'); return;
            }
            let target = document.getElementById('attackTarget').value;
            if(!isAdmin) { inv[type]--; db.ref('users/' + currentUser.toLowerCase() + '/inv').set(inv); }
            
            if (type === 'p5_ninja') { userScore += 100; db.ref('users/' + currentUser.toLowerCase()).update({ score: userScore }); db.ref('attacks').push({ target: target, attacker: currentUser, type: 'p5_ninja', time: Date.now() }); Swal.fire('Hây a!', `Đã cướp 100đ từ ${target}!`, 'success'); } 
            else if (type === 'bomb') { db.ref('attacks').push({ target: target, attacker: currentUser, type: 'bomb', time: Date.now(), damage: 100 }); Swal.fire('Thành công!', `Ném bom trừ 100đ của ${target}!`, 'success'); }
            else { db.ref('attacks').push({ target: target, attacker: currentUser, type: type, time: Date.now() }); Swal.fire('Thành công!', 'Vũ khí đã được gửi đi!', 'success'); }
        }

        // ==========================================
        // 10. GAME 3: QUICK DRAW
        // ==========================================
        const canvas = document.getElementById('drawCanvas'); 
        let ctx = null; window.qdMode = 'draw'; window.qdColor = '#000000';
        let isDrawing = false, currentStroke = [], redoStack = [], qdCountdownTimer = null, hasGuessedCorrectlyThisRound = false;
        
        // Thêm node phase3_winners ở firebase để count số người thắng.
        window.p3CurrentWinnerCount = 0;

        const qdDefaultWords = ["Trà sữa", "Căn tin", "Giám thị", "Đi trễ", "Tình yêu", "Lớp trưởng", "Bóng rổ", "Thanh xuân", "Xe đạp điện", "Giờ ra chơi"];

        function generateHint(word, showLength) { 
            if(!word) return "CHỜ VÁN MỚI"; 
            let firstChar = word.charAt(0).toUpperCase(); 
            let rest = word.slice(1).replace(/[^\s]/g, '_ '); 
            let hint = firstChar + " " + rest;
            if(showLength) { let wordCount = word.split(' ').length; hint += ` (${wordCount} chữ)`; }
            return hint; 
        }

        window.initPhase3 = function() {
            hasGuessedCorrectlyThisRound = false; window.p3CurrentWinnerCount = 0;
            if(canvas) { canvas.width = canvas.parentElement.clientWidth; canvas.height = canvas.parentElement.clientHeight; ctx = canvas.getContext('2d'); }
            if(isAdmin) { document.getElementById('drawerTools').style.display = 'block'; document.getElementById('guesserTools').style.display = 'none'; setupCanvasAdmin(); } 
            else { document.getElementById('drawerTools').style.display = 'none'; document.getElementById('guesserTools').style.display = 'block'; }
        }

        window.qdStartGame = function() {
            let customWord = document.getElementById('qdCustomWord').value.trim(); 
            if(!customWord) return showToast('Admin chưa chọn từ khóa!', '⚠️');
            window.qdClearCanvas(); redoStack = []; db.ref('game3_winners').remove(); // Xóa win list cũ
            db.ref('game3').update({ state: 'playing', word: customWord.toLowerCase(), endTime: Date.now() + serverTimeOffset + 60000 });
            pushFeed(`Admin bắt đầu vẽ! Nhìn hình đoán chữ lấy điểm ngay!`, '🖍️');
        }

        window.qdStopGame = function() { db.ref('game3').update({ state: 'ended' }); }

        window.qdUpdatePermissions = function() {
            let allowExit = document.getElementById('qdAllowExit').checked; let allowNext = document.getElementById('qdAllowNext').checked; let showLengthHint = document.getElementById('qdShowLengthHint').checked;
            db.ref('game3/config').update({ allowExit, allowNext, showLengthHint });
        }
        window.qdClearCanvas = function() { db.ref('drawing/clear').set(Date.now()); db.ref('drawing/strokes').remove(); redoStack = []; if(ctx) ctx.clearRect(0, 0, canvas.width, canvas.height); }

        window.qdUndo = function() {
            db.ref('drawing/strokes').orderByKey().limitToLast(1).once('value', snap => { snap.forEach(child => { redoStack.push(child.val()); db.ref('drawing/strokes/' + child.key).remove(); }); });
            db.ref('drawing/clear').set(Date.now() + 1); setTimeout(() => { db.ref('drawing/strokes').once('value', snap => { snap.forEach(child => window.drawStroke(child.val())); }); }, 100);
        }

        function setupCanvasAdmin() {
            if (!canvas) return;
            const getMousePos = (evt) => { let rect = canvas.getBoundingClientRect(); let cX = evt.clientX !== undefined ? evt.clientX : evt.touches[0].clientX; let cY = evt.clientY !== undefined ? evt.clientY : evt.touches[0].clientY; return { x: (cX - rect.left) / rect.width, y: (cY - rect.top) / rect.height }; }
            const startD = (e) => { e.preventDefault(); isDrawing = true; currentStroke = []; currentStroke.push(getMousePos(e)); redoStack = []; };
            const moveD = (e) => {
                if(!isDrawing) return; e.preventDefault(); let p = getMousePos(e); currentStroke.push(p);
                ctx.lineCap = 'round'; ctx.lineJoin = 'round'; ctx.strokeStyle = window.qdMode === 'erase' ? '#ffffff' : window.qdColor; ctx.lineWidth = window.qdMode === 'erase' ? 40 : document.getElementById('drawSize').value;
                let prevP = currentStroke[currentStroke.length-2];
                ctx.beginPath(); ctx.moveTo(prevP.x * canvas.width, prevP.y * canvas.height); ctx.lineTo(p.x * canvas.width, p.y * canvas.height); ctx.stroke();
            };
            const endD = (e) => { if(!isDrawing) return; isDrawing = false; if(currentStroke.length > 1) { db.ref('drawing/strokes').push({ points: currentStroke, color: window.qdMode === 'erase' ? '#ffffff' : window.qdColor, size: window.qdMode === 'erase' ? 40 : document.getElementById('drawSize').value }); } };
            canvas.onmousedown = startD; canvas.onmousemove = moveD; canvas.onmouseup = endD; canvas.onmouseout = endD;
            canvas.ontouchstart = startD; canvas.ontouchmove = moveD; canvas.ontouchend = endD;
        }

        window.drawStroke = function(stroke) {
            if(!stroke || !stroke.points || stroke.points.length < 2 || !ctx) return;
            ctx.lineCap = 'round'; ctx.lineJoin = 'round'; ctx.strokeStyle = stroke.color; ctx.lineWidth = stroke.size;
            ctx.beginPath(); ctx.moveTo(stroke.points[0].x * canvas.width, stroke.points[0].y * canvas.height);
            for(let i = 1; i < stroke.points.length; i++) { ctx.lineTo(stroke.points[i].x * canvas.width, stroke.points[i].y * canvas.height); } ctx.stroke();
        }

        db.ref('game3').on('value', snap => {
            let data = snap.val(); if(!data) return;
            let allowExit = data.config ? data.config.allowExit : true; let allowNext = data.config ? data.config.allowNext : false; let showLengthHint = data.config ? data.config.showLengthHint : false;
            
            const btnExit = document.getElementById('btnQdExit'); const btnNext = document.getElementById('btnQdNext');
            if(btnExit) { btnExit.disabled = !allowExit; btnExit.style.opacity = allowExit ? '1' : '0.5'; }
            if(btnNext) { btnNext.disabled = !allowNext; btnNext.style.opacity = allowNext ? '1' : '0.5'; }
            if(isAdmin && data.config) { let cbHint = document.getElementById('qdShowLengthHint'); if(cbHint) cbHint.checked = showLengthHint; }

            clearInterval(qdCountdownTimer); let displaySpan = document.getElementById('qdTimerDisplay');
            if(data.state === 'playing') {
                document.getElementById('qdGuessInput').disabled = false; 
                if(data.word) document.getElementById('qdWordHintTop').innerText = generateHint(data.word, showLengthHint);

                qdCountdownTimer = setInterval(() => {
                    let timeLeft = Math.floor((data.endTime - (Date.now() + serverTimeOffset)) / 1000);
                    if(timeLeft <= 0) { clearInterval(qdCountdownTimer); if(displaySpan) displaySpan.innerText = "00"; if(isAdmin) db.ref('game3').update({ state: 'ended' }); } 
                    else { if(displaySpan) displaySpan.innerText = timeLeft < 10 ? '0'+timeLeft : timeLeft; }
                }, 1000);
            } else {
                if(displaySpan) displaySpan.innerText = "00"; document.getElementById('qdGuessInput').disabled = true; document.getElementById('qdWordHintTop').innerText = "CHỜ VÁN MỚI"; hasGuessedCorrectlyThisRound = false; 
            }
        });

        window.qdSubmitGuess = function() {
            let inputField = document.getElementById('qdGuessInput'); let input = inputField.value.trim().toLowerCase().replace(/\s+/g, ' '); 
            if(hasGuessedCorrectlyThisRound) return showToast('Đã trúng rồi, chờ ván sau nha!', '🎯');
            if(input === '') return;
            db.ref('game3').once('value', snap => {
                let data = snap.val(); if(!data || data.state !== 'playing') return showToast('Ván chưa mở!', '⏳');
                if(data.word && input === data.word) {
                    inputField.value = ''; hasGuessedCorrectlyThisRound = true; 
                    
                    // Thêm mình vào list winner
                    db.ref('game3_winners').push(currentUser);
                    let rank = window.p3CurrentWinnerCount + 1;

                    // Tính điểm tùy theo rank
                    let bonusPoints = rank === 1 ? 100 : 50; 
                    let bonusCoins = rank === 1 ? 50 : 20;

                    userScore += bonusPoints; userCoins += bonusCoins;
                    db.ref('users/' + currentUser.toLowerCase()).update({score: userScore, coins: userCoins});
                    
                    playSfx('sfxWin'); confetti(); 
                    Swal.fire({title:'Chính xác!', html:`Bạn là người <b>Thứ ${rank}</b> đoán đúng!<br>Cộng ${bonusPoints} Điểm & ${bonusCoins} Xu!`, icon:'success'});
                    pushFeed(`<b>${currentUser}</b> đoán trúng từ khóa nhanh thứ ${rank}!`, '⚡');
                } else { playSfx('sfxError'); showToast('Sai bét!', '❌'); }
            });
        }

        window.passPhase3 = function() { if(!isAdmin && userProgress < 4) db.ref('users/'+currentUser.toLowerCase()).update({progress:4}); showNextPhaseAlert(4); }

        // ========================================================
        // 11. GAME 4: LUCKY WHEEL
        // ========================================================
        const canvasWheel = document.getElementById('wheelCanvas'); const ctxWheel = canvasWheel.getContext('2d');
        const wheelPrizes = ["1 Ly Trà Sữa 🧋", "Lì Xì +150 Xu", "1 Hộp Bánh 🍰", "Trúng Mánh +300 Xu", "Chúc May Mắn 😭", "Tràng Pháo Tay 👏"];
        const wheelColors = ['#ff758c', '#ff7eb3', '#a18cd1', '#fbc2eb', '#84fab0', '#8fd3f4'];
        let startAngle = 0; let arc = Math.PI / (wheelPrizes.length / 2); let isSpinning = false;

        function drawWheel() {
            ctxWheel.clearRect(0,0,350,350);
            for(let i=0; i<wheelPrizes.length; i++) {
                let angle = startAngle + i * arc;
                ctxWheel.fillStyle = wheelColors[i]; ctxWheel.beginPath(); ctxWheel.arc(175, 175, 175, angle, angle + arc, false); ctxWheel.lineTo(175, 175); ctxWheel.fill();
                ctxWheel.save(); ctxWheel.fillStyle = "white"; ctxWheel.translate(175 + Math.cos(angle + arc/2) * 120, 175 + Math.sin(angle + arc/2) * 120); ctxWheel.rotate(angle + arc/2 + Math.PI/2);
                ctxWheel.font = "bold 16px Nunito"; ctxWheel.fillText(wheelPrizes[i], -ctxWheel.measureText(wheelPrizes[i]).width/2, 0); ctxWheel.restore();
            }
        } initWheel();
        function initWheel() { drawWheel(); }
        
        function spinWheel() {
            if(isSpinning) return; playSfx('sfxFlip');
            if(!isAdmin && usersData[currentUser.toLowerCase()] && usersData[currentUser.toLowerCase()].spin >= 1) { return Swal.fire({title:'Hết lượt!', text:'Chỉ được quay 1 lần!', icon:'warning'}); }
            isSpinning = true; let spinTime = 0; let spinTimeTotal = Math.random() * 3000 + 4000; let spinAngleStart = Math.random() * 10 + 10;
            function rotate() {
                spinTime += 30; if(spinTime >= spinTimeTotal) { stopRotate(); return; }
                let spinAngle = spinAngleStart - easeOut(spinTime, 0, spinAngleStart, spinTimeTotal); startAngle += (spinAngle * Math.PI / 180); drawWheel(); requestAnimationFrame(rotate);
            } rotate();
        }

        function stopRotate() {
            isSpinning = false; playSfx('sfxWin'); confetti();
            let degrees = startAngle * 180 / Math.PI + 90; let arcd = arc * 180 / Math.PI; let index = Math.floor((360 - degrees % 360) / arcd);
            
            let prizeStr = wheelPrizes[index];
            if(!isAdmin) {
                let updates = { spin: 1 };
                if (prizeStr.includes("150 Xu")) updates.coins = userCoins + 150;
                if (prizeStr.includes("300 Xu")) updates.coins = userCoins + 300;
                if(userProgress < 5) updates.progress = 5;
                db.ref('users/' + currentUser.toLowerCase()).update(updates);
            }
            pushFeed(`<b>${currentUser}</b> vừa quay trúng <b>${prizeStr}</b>! 🎁`, '🎡'); 
            Swal.fire({title:'Chúc mừng!', html:`Bạn đã quay trúng: <br><b style="font-size:24px; color:#ff758c;">${prizeStr}</b>`, icon:'success'}).then(() => showNextPhaseAlert(5));
        }

        function easeOut(t, b, c, d) { let ts = (t/=d)*t; let tc = ts*t; return b+c*(tc + -3*ts + 3*t); }

        // ==========================================
        // 12. GAME 5: CHẠY BO CĂN TIN (REALTIME + HẢO MAMA)
        // ==========================================
        let p5_score = 0; let p5_timeLeft = 180; let p5_isGameRunning = false;
        let p5_catcherX = 150; let p5_speed = 10; let p5_items = []; 
        let p5_animFrame, p5_spawner, p5_timerInterval; 
        let p5_isMovingLeft = false; let p5_isMovingRight = false; let p5_isFrozen = false;
        let p5_currentDifficulty = 1; let p5_spawnTime = 850; let p5_baseDropSpeed = 3;
        let p5_menuOpen = false; 

        let p5_attackCountFrogTomato = {}; // Track frog+tomato attacks per player
        
        const p5_items_easy = [
            { icon: '🧋', type: 'good', points: 15, chance: 30 }, { icon: '🍰', type: 'good', points: 25, chance: 20 },
            { icon: '🪙', type: 'coin', points: 10, chance: 15 }, { icon: '📄', type: 'bad', points: -20, chance: 5 }, 
            { icon: '💣', type: 'bomb', points: -50, chance: 5 }, { icon: '❄️', type: 'ice', points: 0, chance: 2 }, 
            { icon: '🍅', type: 'tomato', points: 0, chance: 3 }, { icon: '💎', type: 'diamond', points: 100, chance: 10 }, 
            { icon: '🥷', type: 'ninja', points: 0, chance: 2 }, { icon: '👩‍🏫', type: 'mama', points: 0, chance: 5 }, { icon: '🔮', type: 'secret', points: 0, chance: 3 }
        ];
        const p5_items_normal = [
            { icon: '🧋', type: 'good', points: 15, chance: 20 }, { icon: '🍰', type: 'good', points: 25, chance: 15 },
            { icon: '🪙', type: 'coin', points: 10, chance: 10 }, { icon: '📄', type: 'bad', points: -20, chance: 10 }, 
            { icon: '💣', type: 'bomb', points: -50, chance: 10 }, { icon: '❄️', type: 'ice', points: 0, chance: 10 }, 
            { icon: '🍅', type: 'tomato', points: 0, chance: 5 }, { icon: '💎', type: 'diamond', points: 100, chance: 5 }, 
            { icon: '🥷', type: 'ninja', points: 0, chance: 5 }, { icon: '👩‍🏫', type: 'mama', points: 0, chance: 5 }, { icon: '🔮', type: 'secret', points: 0, chance: 5 }
        ];
        const p5_items_hard = [
            { icon: '🧋', type: 'good', points: 15, chance: 10 }, { icon: '🍰', type: 'good', points: 25, chance: 5 },
            { icon: '🪙', type: 'coin', points: 10, chance: 5 }, { icon: '📄', type: 'bad', points: -20, chance: 15 }, 
            { icon: '💣', type: 'bomb', points: -50, chance: 20 }, { icon: '❄️', type: 'ice', points: 0, chance: 10 }, 
            { icon: '🍅', type: 'tomato', points: 0, chance: 10 }, { icon: '💎', type: 'diamond', points: 100, chance: 2 }, 
            { icon: '🥷', type: 'ninja', points: 0, chance: 8 }, { icon: '👩‍🏫', type: 'mama', points: 0, chance: 5 }, { icon: '🔮', type: 'secret', points: 0, chance: 10 }
        ];

        let p5_active_item_list = p5_items_easy;

        window.initPhase5 = function() {
            document.body.classList.add('static-bg'); // Nền tĩnh
            p5_score = 0; p5_timeLeft = 180; p5_isGameRunning = true; p5_isFrozen = false; mamaBuffUntil = 0;
            p5_items.forEach(item => { if(item && item.el) item.el.remove(); }); p5_items = [];
            p5_active_item_list = p5_items_easy; p5_spawnTime = 850; p5_baseDropSpeed = 3;
            
            document.getElementById('p5Score').innerText = p5_score; document.getElementById('p5TimerDisplay').innerText = p5_timeLeft;
            const gameArea = document.getElementById('p5GameArea'); if(gameArea) gameArea.style.filter = "none";
            const catcher = document.getElementById('p5Catcher'); if (catcher && gameArea) { catcher.style.left = (gameArea.offsetWidth / 2) - 35 + 'px'; }

            clearInterval(p5_timerInterval);
            p5_timerInterval = setInterval(() => {
                if(!p5_isGameRunning) return;
                p5_timeLeft--; document.getElementById('p5TimerDisplay').innerText = p5_timeLeft;
                if(p5_timeLeft === 179) { p5_active_item_list = p5_items_easy; p5_baseDropSpeed = 3; p5_spawnTime = 850; resetP5Spawner(); showToast('Độ khó: DỄ', '🟢'); }
                if(p5_timeLeft === 120) { p5_active_item_list = p5_items_normal; p5_baseDropSpeed = 5; p5_spawnTime = 550; resetP5Spawner(); showToast('Độ khó: BÌNH THƯỜNG', '🟡'); }
                if(p5_timeLeft === 40) { p5_active_item_list = p5_items_hard; p5_baseDropSpeed = 8; p5_spawnTime = 330; resetP5Spawner(); showToast('Độ khó: SIÊU KHÓ', '🔴'); }
                if(p5_timeLeft <= 0) endGame5();
            }, 1000);

            resetP5Spawner(); cancelAnimationFrame(p5_animFrame); p5_gameLoop();
        }

        function resetP5Spawner() { clearInterval(p5_spawner); p5_spawner = setInterval(spawnP5Item, p5_spawnTime); }

        window.leavePhase5Early = function() {
            playSfx('sfxClick');
            Swal.fire({ title: 'Thoát sớm?', text: 'Thoát bây giờ sẽ mất toàn bộ điểm và xu nhặt được ván này!', icon: 'warning', showCancelButton: true, confirmButtonText: 'Vẫn thoát', confirmButtonColor: '#ff4757' }).then(r => {
                if(r.isConfirmed) { 
                    p5_isGameRunning = false; clearInterval(p5_spawner); clearInterval(p5_timerInterval); 
                    db.ref('users/' + currentUser.toLowerCase()).update({ p5_score: 0, score: userScore }); // Trả điểm
                    document.body.classList.remove('static-bg'); backToHub(); 
                }
            });
        }

        function spawnP5Item() {
            if (!p5_isGameRunning) return;
            const gameArea = document.getElementById('p5GameArea'); if (!gameArea) return;
            let rand = Math.random() * 100; let cumulative = 0; let selectedType = p5_active_item_list[0];
            for (let type of p5_active_item_list) { cumulative += type.chance; if (rand <= cumulative) { selectedType = type; break; } }
            const el = document.createElement('div'); el.innerHTML = selectedType.icon; el.style.position = 'absolute'; el.style.fontSize = '35px'; el.style.top = '-40px'; el.style.left = Math.random() * (gameArea.offsetWidth - 40) + 'px'; el.style.filter = 'drop-shadow(0 5px 5px rgba(0,0,0,0.3))';
            gameArea.appendChild(el); p5_items.push({ el: el, y: -40, speed: p5_baseDropSpeed + Math.random() * 3, type: selectedType.type, points: selectedType.points });
        }

        function p5_gameLoop() {
            if (!p5_isGameRunning) { p5_animFrame = requestAnimationFrame(p5_gameLoop); return; }
            const gameArea = document.getElementById('p5GameArea'); const catcher = document.getElementById('p5Catcher');
            if (!gameArea || !catcher) return; 

            const mapW = gameArea.offsetWidth; const catcherW = catcher.offsetWidth || 70;
            if (!p5_isFrozen) { if (p5_isMovingLeft) p5_catcherX -= p5_speed; if (p5_isMovingRight) p5_catcherX += p5_speed; }
            if (p5_catcherX < 0) p5_catcherX = 0; if (p5_catcherX > mapW - catcherW) p5_catcherX = mapW - catcherW;
            catcher.style.left = p5_catcherX + 'px';

            let cRect = catcher.getBoundingClientRect(); let scoreChanged = false;
            let isBuffed = Date.now() < mamaBuffUntil;

            for (let i = p5_items.length - 1; i >= 0; i--) {
                let item = p5_items[i]; if(!item || !item.el) { p5_items.splice(i, 1); continue; }
                item.y += item.speed; item.el.style.top = item.y + 'px'; let iRect = item.el.getBoundingClientRect();

                if (iRect.bottom > cRect.top + 10 && iRect.top < cRect.bottom && iRect.right > cRect.left + 10 && iRect.left < cRect.right - 10) {
                    let finalPoints = item.points;
                    if(isBuffed && finalPoints > 0) finalPoints *= 2; // Buff Hảo Mama

                    if (item.type === 'good' || item.type === 'diamond') { p5_score += finalPoints; playSfx('sfxMatch'); scoreChanged = true; } 
                    else if (item.type === 'coin') { userCoins += finalPoints; db.ref('users/' + currentUser.toLowerCase()).update({ coins: userCoins }); document.getElementById('myGlobalCoins').innerText = userCoins.toLocaleString(); playSfx('sfxMatch'); } 
                    else if (item.type === 'bad') { p5_score += item.points; playSfx('sfxError'); scoreChanged = true; } 
                    else if (item.type === 'bomb') { p5_score += item.points; playSfx('sfxError'); scoreChanged = true; gameArea.style.background = 'rgba(255,0,0,0.4)'; setTimeout(() => { gameArea.style.background = 'url("https://www.transparenttextures.com/patterns/cubes.png"), linear-gradient(to bottom, #e0f7fa, #fff)'; }, 500); }
                    else if (item.type === 'ice') { playSfx('sfxAttack'); p5_isFrozen = true; catcher.style.filter = "grayscale(1) hue-rotate(180deg)"; setTimeout(() => { p5_isFrozen = false; catcher.style.filter = "drop-shadow(0 10px 10px rgba(0,0,0,0.4))"; }, 4000); }
                    else if (item.type === 'tomato') { triggerTomatoSplat(); }
                    else if (item.type === 'mama') { triggerMama(); }
                    else if (item.type === 'gift') { playSfx('sfxWin'); db.ref('users/' + currentUser.toLowerCase()).update({ ammo: userAmmo + 1 }); inv.bomb++; db.ref('users/' + currentUser.toLowerCase() + '/inv').set(inv); showToast('Lụm được 1 Quả Bom!', '🎁'); }
                    else if (item.type === 'ninja') {
                        playSfx('sfxHover'); let targets = Object.keys(usersData).filter(u => !adminRoles.includes(u) && u !== currentUser.toLowerCase() && usersData[u].online);
                        if(targets.length > 0) { let randomTarget = targets[Math.floor(Math.random() * targets.length)]; p5_score += 100; scoreChanged = true; db.ref('attacks').push({ target: randomTarget, attacker: currentUser, type: 'p5_ninja', time: Date.now() }); showToast(`Vừa cướp 100đ của ${usersData[randomTarget].name || randomTarget}!`, '🥷'); }
                    }
                    else if (item.type === 'secret') {
                        let randomPoints = Math.floor(Math.random() * 201) - 100; if(isBuffed && randomPoints>0) randomPoints *= 2; p5_score += randomPoints; scoreChanged = true;
                        if(randomPoints > 0) { playSfx('sfxMatch'); showToast(`Bí mật: +${randomPoints} điểm!`, '🔮'); } else { playSfx('sfxError'); showToast(`Bí mật: Bị trừ ${Math.abs(randomPoints)} điểm!`, '💀'); }
                    }

                    if(p5_score < 0) p5_score = 0; 
                    let elScore = document.getElementById('p5Score'); if(elScore) elScore.innerText = p5_score;
                    item.el.remove(); p5_items.splice(i, 1);
                } else if (item.y > (gameArea.offsetHeight || 500)) { item.el.remove(); p5_items.splice(i, 1); }
            }
            if(scoreChanged) { db.ref('users/' + currentUser.toLowerCase()).update({ p5_score: p5_score, score: userScore + p5_score }); } // Update Realtime
            p5_animFrame = requestAnimationFrame(p5_gameLoop);
        }

        window.endGame5 = function() {
            p5_isGameRunning = false; clearInterval(p5_spawner); clearInterval(p5_timerInterval); playSfx('sfxWin'); confetti();
            db.ref('users/' + currentUser.toLowerCase()).update({ score: userScore + p5_score, p5_score: 0 }); // Xóa điểm tạm
            if (userProgress < 6 && !isAdmin) { db.ref('users/' + currentUser.toLowerCase()).update({ progress: 6 }); }
            document.body.classList.remove('static-bg');
            Swal.fire({ title: 'SỐNG SÓT THÀNH CÔNG! ⏱️', html: `Cậu đã trụ lại tới cùng và gom được: <b style="color:#ff758c; font-size: 24px;">${p5_score} Điểm</b>!<br>Số điểm này đã được cộng vào Bảng Vàng.`, icon: 'success' }).then(() => { if(typeof showNextPhaseAlert === "function") showNextPhaseAlert(6); });
        }

        window.startP5Move = function(dir) { if (dir === -1) p5_isMovingLeft = true; if (dir === 1) p5_isMovingRight = true; }
        window.stopP5Move = function() { p5_isMovingLeft = false; p5_isMovingRight = false; }
        
        // ==========================================
        // PHASE 6: EMOJI (ADMIN TÙY CHỈNH)
        // ==========================================
        let p6_streak = 0;
        function initPhase6() {
            p6_streak = 0; document.getElementById('p6Streak').innerText = p6_streak;
            if(isAdmin) { document.getElementById('p6AdminTools').style.display = 'block'; }
            
            // Lắng nghe câu hỏi mới từ Admin
            db.ref('phase6_active').on('value', snap => {
                let q = snap.val();
                if(q && q.status === 'playing') {
                    document.getElementById('p6EmojiDisplay').innerText = q.emoji;
                    document.getElementById('p6Hint').innerText = "Gợi ý: " + q.hint;
                    document.getElementById('p6AnswerInput').disabled = false;
                    document.getElementById('btnP6Submit').disabled = false;
                    document.getElementById('btnP6Submit').style.opacity = '1';
                } else {
                    document.getElementById('p6EmojiDisplay').innerText = "❓❓❓";
                    document.getElementById('p6Hint').innerText = "Đang chờ Admin ra đề...";
                    document.getElementById('p6AnswerInput').disabled = true;
                    document.getElementById('btnP6Submit').disabled = true;
                    document.getElementById('btnP6Submit').style.opacity = '0.5';
                }
            });
        }

        window.p6AdminPushQuestion = function() {
            let emj = document.getElementById('p6AdminEmoji').value; let hint = document.getElementById('p6AdminHint').value; let ans = document.getElementById('p6AdminAns').value.toLowerCase().replace(/\s+/g, '');
            if(!emj || !ans) return showToast('Nhập đủ icon và đáp án!', '⚠️');
            db.ref('phase6_active').set({ emoji: emj, hint: hint, answer: ans, status: 'playing' });
            pushFeed(`Admin vừa phát một câu Emoji mới! Hãy đoán ngay!`, '🕵️‍♀️');
        }
        window.p6AdminEndGame = function() { db.ref('phase6_active').set({ status: 'ended' }); showToast('Đã đóng câu hỏi!', '🛑'); }

        function checkP6Answer() {
            let input = document.getElementById('p6AnswerInput').value.trim().toLowerCase();
            let normalizedInput = input.normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/đ/g, "d").replace(/Đ/g, "D").trim().replace(/\s+/g, '');
            
            db.ref('phase6_active').once('value', snap => {
                let q = snap.val(); if(!q || q.status !== 'playing') return showToast('Chưa có câu hỏi!', '⏳');
                if (normalizedInput === q.answer) {
                    playSfx('sfxMatch'); p6_streak++; document.getElementById('p6Streak').innerText = p6_streak;
                    document.getElementById('p6AnswerInput').value = "";
                    
                    let pointsEarned = 200 * p6_streak;
                    if(!isAdmin) { userScore += pointsEarned; db.ref('users/' + currentUser.toLowerCase()).update({ score: userScore }); }
                    
                    Swal.fire({title: 'Chính xác!', html: `<b>+${pointsEarned} Điểm</b> (Streak: ${p6_streak})<br>Chờ câu tiếp theo từ Admin!`, icon: 'success', timer: 2000, showConfirmButton: false});
                } else {
                    playSfx('sfxError'); p6_streak = 0; document.getElementById('p6Streak').innerText = p6_streak;
                    Swal.fire({title:'Sai rồi nha! ❌', text:'Streak được reset về 0. Câu tiếp theo sẽ là 200 điểm!', icon:'error', timer: 2000, showConfirmButton: false});
                }
            });
        }

        // ==========================================
        // 14. PHASE 7: BINGO GACHA
        // ==========================================
        const bingoWords = ["Phạm Võ Việt Anh", "Cô Hảo", "Gia Huy", "Ngọc Mai", "Trà Sữa", "Thầy Hiệu Trưởng", "Bánh Tráng", "Giám thị", "Học Bá", "PECY", "Sân Bóng", "Mì Tôm", "Cúp Học", "Đi Trễ", "Nhuộm Tóc", "Thư Viện", "Bóng Rổ", "Chạy Bền", "Lớp Trưởng", "Tình Yêu", "Thanh Xuân", "Ngủ Gật", "Kiểm Tra 15p", "Xe Đạp Điện"];
        let myBingoCells = []; window.isBingoClaimed = false;

        const gachaItemsBingo = [
            { text: '+50 Điểm', bg: '#2ecc71', action: () => { userScore+=50; db.ref('users/'+currentUser.toLowerCase()).update({score:userScore}); } },
            { text: '+100 Điểm', bg: '#27ae60', action: () => { userScore+=100; db.ref('users/'+currentUser.toLowerCase()).update({score:userScore}); } },
            { text: '+50 Xu', bg: '#f1c40f', action: () => { userCoins+=50; db.ref('users/'+currentUser.toLowerCase()).update({coins:userCoins}); document.getElementById('myGlobalCoins').innerText = userCoins.toLocaleString(); } },
            { text: '💰 Lì Xì (200 Xu)', bg: '#e67e22', action: () => { userCoins+=200; db.ref('users/'+currentUser.toLowerCase()).update({coins:userCoins}); } },
            { text: '💣 1 Quả Bom', bg: '#e74c3c', action: () => { inv.bomb++; db.ref('users/'+currentUser.toLowerCase()+'/inv').set(inv); } },
            { text: '🛡️ 1 Cái Khiên', bg: '#3498db', action: () => { inv.shield++; db.ref('users/'+currentUser.toLowerCase()+'/inv').set(inv); } },
            { text: '💩 Xui Xẻo (-20đ)', bg: '#34495e', action: () => { userScore-=20; db.ref('users/'+currentUser.toLowerCase()).update({score:userScore}); } }
        ];

        window.initPhase7 = function() {
            if(isAdmin) document.getElementById('p7AdminTools').style.display = 'block';
            myBingoCells = []; isBingoClaimed = false; document.getElementById('btnBingoCall').style.display = 'none'; document.getElementById('p7WaitText').style.display = 'none';
            const grid = document.getElementById('p7BingoGrid'); grid.innerHTML = ''; grid.style.pointerEvents = 'auto';
            
            let shuffled = bingoWords.sort(() => Math.random() - 0.5); let cellIndex = 0;
            for(let i=0; i<25; i++) {
                const cell = document.createElement('div'); cell.className = 'bingo-cell';
                if(i === 12) { cell.classList.add('stamped', 'free'); cell.innerText = "FREE"; myBingoCells.push(true); } 
                else {
                    cell.innerText = shuffled[cellIndex]; cellIndex++; myBingoCells.push(false);
                    // Rải gacha
                    if(Math.random() < 0.25) { let randIdx = Math.floor(Math.random() * gachaItemsBingo.length); cell.dataset.gachaIdx = randIdx; }
                    
                    cell.onclick = function() {
                        if(this.classList.contains('stamped') || isBingoClaimed) return;
                        this.classList.add('stamped'); myBingoCells[i] = true; playSfx('sfxFlip');
                        
                        // Bóc Gacha
                        if(this.dataset.gachaIdx && !isAdmin) {
                            playSfx('sfxMatch'); let gItem = gachaItemsBingo[this.dataset.gachaIdx];
                            let popup = document.createElement('div'); popup.className = 'gacha-popup'; popup.innerText = gItem.text; popup.style.background = gItem.bg;
                            this.appendChild(popup); gItem.action(); // Thực thi cộng điểm/xu ngay lập tức
                        }
                        checkBingoLines();
                    }
                }
                grid.appendChild(cell);
            }
        }

        const bLines = [ [0,1,2,3,4], [5,6,7,8,9], [10,11,12,13,14], [15,16,17,18,19], [20,21,22,23,24], [0,5,10,15,20], [1,6,11,16,21], [2,7,12,17,22], [3,8,13,18,23], [4,9,14,19,24], [0,6,12,18,24], [4,8,12,16,20] ];
        function checkBingoLines() { if(!isBingoClaimed && bLines.some(line => line.every(idx => myBingoCells[idx] === true))) { document.getElementById('btnBingoCall').style.display = 'block'; } }

        window.claimBingo = function() {
            isBingoClaimed = true; document.getElementById('p7BingoGrid').style.pointerEvents = 'none'; // Khóa bảng
            document.getElementById('btnBingoCall').style.display = 'none'; document.getElementById('p7WaitText').style.display = 'block';
            
            db.ref('bingo_winners').transaction(w => {
                if(w === null) w = {};
                let count = Object.keys(w).length;
                if(count < 5 && !isAdmin) {
                    w[Date.now()] = {name: currentUser, claimed: false};
                    return w;
                }
                return undefined; // Abort transaction
            }, (error, committed, snap) => {
                if(committed && !isAdmin) {
                    playSfx('sfxWin'); showToast('Đã gửi Bingo! Chờ Admin duyệt để nhận 200đ!', '⏳');
                } else { Swal.fire('Trễ rồi!', 'Đã có đủ 5 người nhận giải Bingo!', 'error'); }
            });
        }

        window.approveBingo = function(key, playerName) {
            db.ref('users/' + playerName.toLowerCase()).once('value', snap => {
                let u = snap.val(); if(u) {
                    db.ref('users/' + playerName.toLowerCase()).update({score: (u.score||0) + 200});
                    db.ref('bingo_winners/' + key).update({claimed: true});
                    showToast(`Đã trao 200đ cho ${playerName}!`, '✅'); pushFeed(`🎉 <b>${playerName}</b> vừa đạt BINGO và nhận 200đ!`, '🔥');
                }
            });
        }
        window.resetBingoServer = function() { db.ref('bingo_winners').remove(); showToast('Đã làm mới ván Bingo!', '🔄'); }

        // ==========================================
        // 15. PHASE 8: KAHOOT FACE MIX (LOGIC)
        // ==========================================
        let p8_timerInterval; let p8_timeLeft = 10; let p8_hasAnswered = false; let p8_ansStart = 0; let p8_currQ = 1;

        window.initPhase8 = function() {
            p8_currQ = 1; p8_hasAnswered = false; p8_timeLeft = 10; clearInterval(p8_timerInterval);
            if(isAdmin) { document.getElementById('p8AdminTV').style.display = 'block'; document.getElementById('p8PlayerPhone').style.display = 'none'; document.getElementById('p8QCounter').innerText = '1'; }
            else { document.getElementById('p8AdminTV').style.display = 'none'; document.getElementById('p8PlayerPhone').style.display = 'flex'; }
            
            document.getElementById('p8PlayerButtons').style.display = 'none';
            document.getElementById('p8PlayerOverlay').style.display = 'flex';
            document.getElementById('p8PlayerOverlay').style.background = 'rgba(30, 39, 46, 0.95)';
            document.getElementById('p8PlayerOverlay').innerHTML = `<span style="font-size:40px; margin-bottom:10px; animation: idleBounce 2s infinite;">👀</span><span>Hãy nhìn lên TV<br>Chờ Admin mở câu hỏi...</span>`;
        }

        window.handleP8ClientSync = function(state) {
            if(state.step === 'start') {
                p8_hasAnswered = false; p8_ansStart = Date.now(); p8_currQ = state.qNum;
                document.getElementById('p8PlayerOverlay').style.display = 'none'; document.getElementById('p8PlayerButtons').style.display = 'grid';
                playSfx('sfxFlip');
            } else if (state.step === 'lock') {
                document.getElementById('p8PlayerButtons').style.display = 'none'; document.getElementById('p8PlayerOverlay').style.display = 'flex';
                if(!p8_hasAnswered) document.getElementById('p8PlayerOverlay').innerHTML = `<span style="font-size:40px;">⏳</span>Hết Giờ!<br>Chờ kết quả trên TV...`;
            } else if (state.step === 'reveal') {
                if(p8_hasAnswered && window.myP8Answer === state.correct) {
                    playSfx('sfxWin'); userScore+=50; userCoins+=50; db.ref('users/'+currentUser.toLowerCase()).update({score:userScore, coins:userCoins}); document.getElementById('myGlobalCoins').innerText = userCoins.toLocaleString();
                    document.getElementById('p8PlayerOverlay').style.background = 'rgba(46, 204, 113, 0.95)'; document.getElementById('p8PlayerOverlay').innerHTML = `<span style="font-size:50px;">🎉</span><br>CHÍNH XÁC!<br>+50 Điểm & +50 Xu`;
                    confetti();
                } else {
                    playSfx('sfxError'); document.getElementById('p8PlayerOverlay').style.background = 'rgba(231, 76, 60, 0.95)'; document.getElementById('p8PlayerOverlay').innerHTML = `<span style="font-size:50px;">❌</span><br>Sai rồi hoặc Không chọn kịp!`;
                }
            } else if (state.step === 'wait') {
                document.getElementById('p8PlayerOverlay').style.background = 'rgba(30, 39, 46, 0.95)'; document.getElementById('p8PlayerOverlay').innerHTML = `<span style="font-size:40px; margin-bottom:10px;">👀</span><span>Hãy nhìn lên TV<br>Chuẩn bị Câu ${state.qNum}...</span>`;
            }
        }

        window.p8Submit = function(ans, icon) {
            if(p8_hasAnswered) return; p8_hasAnswered = true; window.myP8Answer = ans; playSfx('sfxClick');
            document.getElementById('p8PlayerButtons').style.display = 'none'; document.getElementById('p8PlayerOverlay').style.display = 'flex';
            document.getElementById('p8PlayerOverlay').innerHTML = `<span style="font-size:50px;">${icon}</span><br>Đã gửi đáp án!<br>Chờ hết giờ...`;
            
            // Gửi dữ liệu về Server để Admin đếm
            db.ref('phase8_answers/q' + p8_currQ).push(ans);
        }

        // --- ADMIN CONTROLS PHASE 8 ---
        window.p8AdminStart = function() {
            db.ref('phase8_sync').set({ active: true, step: 'start', qNum: p8_currQ });
            db.ref('phase8_answers/q' + p8_currQ).remove(); // Reset answer count
            
            p8_timeLeft = 10; document.getElementById('p8TvTimer').innerText = p8_timeLeft; document.getElementById('p8TvChart').style.display = 'none';
            document.getElementById('p8BtnStart').style.display = 'none'; document.getElementById('p8BtnChart').style.display = 'none'; document.getElementById('p8BtnAnswer').style.display = 'none'; document.getElementById('p8AdminAnswerSelector').style.display = 'none'; document.getElementById('p8BtnNext').style.display = 'none';
            document.querySelectorAll('#p8TvChart .bar').forEach(b => { b.style.width = '0%'; b.innerText = '0'; b.style.boxShadow = 'inset 0 -5px 0 rgba(0,0,0,0.2)'; b.style.border = 'none'; });
            
            document.getElementById('p8TvImage').innerHTML = `<span style="font-size: 50px;">👤❓</span><span style="margin-top:10px;">ẢNH MIX CÂU ${p8_currQ}</span>`;

            clearInterval(p8_timerInterval);
            p8_timerInterval = setInterval(() => {
                p8_timeLeft--; document.getElementById('p8TvTimer').innerText = p8_timeLeft;
                if(p8_timeLeft <= 0) { 
                    clearInterval(p8_timerInterval); 
                    db.ref('phase8_sync').set({ active: true, step: 'lock', qNum: p8_currQ }); 
                    document.getElementById('p8BtnChart').style.display = 'block'; 
                }
            }, 1000);
        }

        window.p8AdminShowChart = function() {
            document.getElementById('p8BtnChart').style.display = 'none'; document.getElementById('p8TvChart').style.display = 'flex';
            
            // Tự động đếm đáp án thật từ Firebase
            db.ref('phase8_answers/q' + p8_currQ).once('value', snap => {
                let ans = snap.val() || {}; let counts = {A:0, B:0, C:0, D:0}; let total = 0;
                Object.values(ans).forEach(v => { counts[v]++; total++; });
                
                if(total === 0) total = 1; // Avoid divide by zero
                setTimeout(() => { document.getElementById('p8BarA').style.width = (counts.A/total*100) + "%"; document.getElementById('p8BarA').innerText = counts.A; }, 100);
                setTimeout(() => { document.getElementById('p8BarB').style.width = (counts.B/total*100) + "%"; document.getElementById('p8BarB').innerText = counts.B; }, 300);
                setTimeout(() => { document.getElementById('p8BarC').style.width = (counts.C/total*100) + "%"; document.getElementById('p8BarC').innerText = counts.C; }, 500); 
                setTimeout(() => { document.getElementById('p8BarD').style.width = (counts.D/total*100) + "%"; document.getElementById('p8BarD').innerText = counts.D; }, 700);
                
                setTimeout(() => { 
                    document.getElementById('p8BtnAnswer').style.display = 'none'; 
                    document.getElementById('p8AdminAnswerSelector').style.display = 'flex'; // Mở 4 nút để Admin tự chọn cái nào đúng
                }, 1500);
            });
        }

        window.p8AdminShowAnswer = function(correctChar) {
            document.getElementById('p8AdminAnswerSelector').style.display = 'none';
            
            let cBar = document.getElementById('p8Bar' + correctChar); 
            cBar.innerText += " (ĐÁP ÁN ĐÚNG ✅)"; cBar.style.border = "4px solid white"; cBar.style.boxShadow = "0 0 30px yellow";
            
            document.getElementById('p8TvImage').innerHTML = `<span style="font-size: 40px;">👦👧</span><span style="margin-top:10px; color:#2ecc71;">ĐÁP ÁN LÀ: ${correctChar}</span>`;
            
            db.ref('phase8_sync').set({ active: true, step: 'reveal', correct: correctChar, qNum: p8_currQ });
            document.getElementById('p8BtnNext').style.display = 'block';
        }

        window.p8AdminNext = function() {
            p8_currQ++; 
            if(p8_currQ <= 5) { 
                db.ref('phase8_sync').set({ active: true, step: 'wait', qNum: p8_currQ }); 
                document.getElementById('p8BtnStart').style.display = 'block'; 
                document.getElementById('p8QCounter').innerText = p8_currQ; 
                document.getElementById('p8BtnNext').style.display = 'none';
                document.getElementById('p8TvChart').style.display = 'none';
                document.getElementById('p8TvImage').innerHTML = `<span style="font-size: 50px;">👤❓</span><span style="margin-top:10px;">Chuẩn bị câu ${p8_currQ}...</span>`;
            } 
            else { Swal.fire('KẾT THÚC!', 'Đã hoàn thành 5 câu Phase 8!', 'success'); db.ref('phase8_sync').set({ active: false }); }
        }

    