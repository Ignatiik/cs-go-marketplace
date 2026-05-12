// CS:GO Marketplace - Основная логика
$(document).ready(function() {
    // Инициализация корзины
    let cart = JSON.parse(localStorage.getItem('csgo-cart')) || [];
    updateCartCounter();

    // Проверка авторизации
    checkAuthStatus();

    // Добавление в корзину
    $('body').on('click', '.add-to-cart', function() {
        const itemName = $(this).data('item');
        const itemPrice = $(this).data('price');
        
        cart.push({
            name: itemName,
            price: itemPrice,
            id: Date.now() + Math.random(),
            quantity: 1
        });
        
        updateCartCounter();
        saveCartToStorage();
        showSuccessNotification(`🎉 "${itemName}" добавлен в корзину!`);
        
        $(this).text('Добавлено!').addClass('btn-success').prop('disabled', true);
        setTimeout(() => {
            $(this).text('В корзину').removeClass('btn-success').prop('disabled', false);
        }, 2000);
    });

    // Фильтрация товаров
    $('#category-filter, #quality-filter').on('change', filterProducts);
    $('#search-input').on('input', filterProducts);
    $('#reset-filters').on('click', resetFilters);

    // Кнопка выхода
    $('#logout-btn').on('click', function(e) {
        e.preventDefault();
        localStorage.removeItem('currentUser');
        checkAuthStatus();
        showSuccessNotification('👋 Вы вышли из аккаунта');
    });

    function filterProducts() {
        const category = $('#category-filter').val();
        const quality = $('#quality-filter').val();
        const searchText = $('#search-input').val().toLowerCase();
        
        $('.col-lg-3').each(function() {
            const itemCategory = $(this).data('category');
            const itemQuality = $(this).data('quality');
            const itemName = $(this).find('h5').text().toLowerCase();
            const itemDesc = $(this).find('p').text().toLowerCase();
            
            const categoryMatch = category === 'all' || itemCategory === category;
            const qualityMatch = quality === 'all' || itemQuality === quality;
            const searchMatch = searchText === '' || 
                               itemName.includes(searchText) || 
                               itemDesc.includes(searchText);
            
            if (categoryMatch && qualityMatch && searchMatch) {
                $(this).show();
            } else {
                $(this).hide();
            }
        });
    }

    function resetFilters() {
        $('#category-filter').val('all');
        $('#quality-filter').val('all');
        $('#search-input').val('');
        filterProducts();
        showSuccessNotification('Фильтры сброшены!');
    }

    function updateCartCounter() {
        const totalItems = cart.reduce((sum, item) => sum + (item.quantity || 1), 0);
        $('#cart-count').text(totalItems);
    }

    function saveCartToStorage() {
        localStorage.setItem('csgo-cart', JSON.stringify(cart));
    }

    function showSuccessNotification(message) {
        const notification = $(`
            <div class="alert alert-success position-fixed" 
                 style="top: 20px; right: 20px; z-index: 9999; min-width: 300px;">
                ${message}
            </div>
        `);
        
        $('body').append(notification);
        
        setTimeout(() => {
            notification.fadeOut(500, function() {
                $(this).remove();
            });
        }, 3000);
    }

    function checkAuthStatus() {
        const currentUser = localStorage.getItem('currentUser');
        const user = currentUser ? JSON.parse(currentUser) : null;
        
        if (user) {
            $('#userDropdown').html(`👤 ${user.username}`);
            $('.dropdown-menu .dropdown-item').eq(0).hide(); // Войти
            $('.dropdown-menu .dropdown-item').eq(1).hide(); // Зарегистрироваться
            $('.dropdown-menu .dropdown-item').eq(3).show(); // Выйти
        } else {
            $('#userDropdown').html('👤 Аккаунт');
            $('.dropdown-menu .dropdown-item').eq(0).show(); // Войти
            $('.dropdown-menu .dropdown-item').eq(1).show(); // Зарегистрироваться
            $('.dropdown-menu .dropdown-item').eq(3).hide(); // Выйти
        }
    }

    console.log('CS:GO Marketplace initialized!');
});