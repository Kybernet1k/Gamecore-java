document.addEventListener("DOMContentLoaded", () => {
    const profileLink = document.getElementById("profileLink");
    const avatar = document.querySelector(".avatar");
    if (!profileLink || !avatar) return;

    const cachedUser = JSON.parse(localStorage.getItem('user_cache'));
    if (cachedUser && cachedUser.avatar) {
        avatar.src = cachedUser.avatar;
        profileLink.href = "/profile";
    }

    const themeToggle = document.getElementById('theme-toggle');
    if (themeToggle) {
        const currentTheme = localStorage.getItem('theme');
        if (currentTheme === 'dark') {
            document.body.classList.add('dark-theme');
            themeToggle.classList.add('active');
        }
    }

    fetch('/api/profile/getuser', {
        headers: { 'Authorization': 'Bearer ' + localStorage.getItem('token') }
    })
        .then(res => {
            if (!res.ok) throw new Error("Not authorized");
            return res.json();
        })
        .then(data => {
            if (data.username) {
                profileLink.href = "/profile";
                const newAvatar = data.avatar || "/img/default.png";

                if (avatar.src !== newAvatar) {
                    avatar.src = newAvatar;
                }

                localStorage.setItem('user_cache', JSON.stringify({
                    username: data.username,
                    avatar: newAvatar
                }));
            }
        })
        .catch(() => {
            localStorage.removeItem('user_cache');
            localStorage.removeItem('token');
            profileLink.href = "/login";
            avatar.src = "/img/default.png";
        });
});

document.addEventListener("DOMContentLoaded", () => {
    const cart = JSON.parse(localStorage.getItem('cart') || '[]');
    updateCartBadge(cart.length);
    const searchInput = document.getElementById("gameSearch");
    const searchResults = document.getElementById("searchResults");
    const searchResultsContainer = document.getElementById("searchResultsContainer");

    if (!searchInput || !searchResults) return;

    searchInput.addEventListener('input', async function () {
        const request = this.value.trim();

        if (request.length < 2) {
            searchResultsContainer.style.display = "none";
            searchResults.innerHTML = "";
            return;
        }

        try {
            const res = await fetch(`/api/games?search=${encodeURIComponent(request)}`);
            if (!res.ok) return;

            const games = await res.json();

            if (games.length === 0) {
                searchResults.innerHTML = "<li style='padding:10px; color:gray'>Не знайдено</li>";
                searchResults.style.display = "block";
                searchResultsContainer.style.display = "block";
                return;
            }

            searchResults.innerHTML = games.map(game => `
        <li>
            <a href="/games/${game.gameId}" class="result-item">
                <img src="${game.gameImage}" alt="${game.gameName}">
                <span>${game.gameName} - ${game.price.toFixed(0)} грн</span>
            </a>
        </li>
        `).join("");

            searchResults.style.display = "block";
            searchResultsContainer.style.display = "block";
        } catch (e) {
            console.error(e);
        }
    });

    document.addEventListener("click", (event) => {
        if (!searchInput.contains(event.target) && !searchResults.contains(event.target)) {
            searchResults.style.display = "none";
            searchResultsContainer.style.display = "none";
        }
    });
});

const themeToggle = document.getElementById('theme-toggle');
if (themeToggle) {
    const currentTheme = localStorage.getItem('theme');
    if (currentTheme === 'dark') {
        document.body.classList.add('dark-theme');
        themeToggle.classList.add('active');
    }

    themeToggle.addEventListener('click', () => {
        document.body.classList.toggle('dark-theme');
        themeToggle.classList.toggle('active');
        const theme = document.body.classList.contains('dark-theme') ? 'dark' : 'light';
        localStorage.setItem('theme', theme);
    });
}

const menuButton = document.querySelector('.menu_button');
const menu = document.querySelector('#menu');
const items = document.querySelectorAll('#menu li');

if (menuButton && menu) {
    menuButton.addEventListener('click', () => {
        menuButton.classList.toggle('open');
        if (menu.classList.contains('disp')) {
            menu.classList.remove('disp');
            menu.style.display = "flex";
            showList();
        } else {
            hideList();
        }
    });
}

function showList() {
    items.forEach((item, index) => {
        setTimeout(() => item.classList.add('visible'), index * 200);
    });
};

function hideList() {
    items.forEach((item, index) => {
        setTimeout(() => item.classList.remove('visible'), index * 50);
    });
    setTimeout(() => menu.classList.add('disp'), items.length * 75);
}

function updateCartBadge(count) {
    const badge = document.getElementById("cartBadge");
    if (badge) {
        badge.innerText = count;
        badge.style.display = count > 0 ? "block" : "none";
    }
}

async function LogOut() {
    localStorage.removeItem('token');
    window.location.href = "/";
}