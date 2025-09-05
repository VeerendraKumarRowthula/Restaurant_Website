# Spring Boot Backend for E-commerce Frontend

This is a complete Spring Boot backend application that provides REST APIs for product management, cart operations, and user authentication. It's designed to work with your existing HTML/CSS/JavaScript frontend.

## Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/example/shop/
│   │   │   ├── ShopBackendApplication.java          # Main Spring Boot application
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java             # Security configuration
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java             # Authentication endpoints
│   │   │   │   ├── ProductController.java          # Product CRUD endpoints
│   │   │   │   └── CartController.java             # Cart management endpoints
│   │   │   ├── dto/
│   │   │   │   ├── AuthResponse.java               # JWT response DTO
│   │   │   │   ├── LoginRequest.java               # Login request DTO
│   │   │   │   └── RegisterRequest.java            # Registration request DTO
│   │   │   ├── model/
│   │   │   │   ├── User.java                       # User entity
│   │   │   │   ├── Product.java                    # Product entity
│   │   │   │   └── Cart.java                       # Cart entity
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java             # User data access
│   │   │   │   ├── ProductRepository.java          # Product data access
│   │   │   │   └── CartRepository.java             # Cart data access
│   │   │   ├── security/
│   │   │   │   ├── JwtUtil.java                    # JWT utility class
│   │   │   │   ├── JwtAuthenticationFilter.java    # JWT filter
│   │   │   │   └── CustomUserDetailsService.java   # User details service
│   │   │   └── service/
│   │   │       ├── AuthService.java                # Authentication business logic
│   │   │       ├── ProductService.java             # Product business logic
│   │   │       └── CartService.java                # Cart business logic
│   │   └── resources/
│   │       └── application.properties              # Application configuration
│   └── test/                                       # Test files
├── pom.xml                                         # Maven dependencies
└── README.md                                       # This file
```

## Setup Instructions

### 1. Database Setup

#### Option A: MySQL (Recommended for Production)
1. Install MySQL and create a database:
```sql
CREATE DATABASE shopdb;
```

2. Update `application.properties` with your MySQL credentials:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

#### Option B: H2 (For Development/Testing)
1. Comment out MySQL configuration in `application.properties`
2. Uncomment H2 configuration
3. Access H2 console at: `http://localhost:8080/h2-console`

### 2. Run the Application

```bash
cd backend
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication (`/api/auth`)

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
    "username": "john_doe",
    "password": "password123"
}
```

**Response:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "username": "john_doe"
}
```

### Products (`/api/products`)

#### Get All Products
```http
GET /api/products
```

#### Get Product by ID
```http
GET /api/products/{id}
```

#### Get Products by Category
```http
GET /api/products/category/{category}
```

#### Search Products
```http
GET /api/products/search?name={productName}
```

#### Create Product (Admin only)
```http
POST /api/products
Authorization: Bearer {token}
Content-Type: application/json

{
    "name": "Delicious Pizza",
    "category": "Main Course",
    "price": 15.99,
    "description": "Fresh ingredients pizza",
    "imageUrl": "/images/pizza.jpg"
}
```

### Cart (`/api/cart`) - Requires Authentication

#### Get Cart Items
```http
GET /api/cart
Authorization: Bearer {token}
```

#### Add to Cart
```http
POST /api/cart/add?productId={id}&quantity={qty}
Authorization: Bearer {token}
```

#### Update Quantity
```http
PUT /api/cart/update?productId={id}&quantity={qty}
Authorization: Bearer {token}
```

#### Remove Item
```http
DELETE /api/cart/remove?productId={id}
Authorization: Bearer {token}
```

#### Clear Cart
```http
DELETE /api/cart/clear
Authorization: Bearer {token}
```

## Frontend Integration Examples

### 1. Authentication Functions

```javascript
// Store JWT token
let authToken = null;

// Register user
async function register(username, email, password) {
    try {
        const response = await fetch('http://localhost:8080/api/auth/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, email, password })
        });
        
        if (response.ok) {
            alert('Registration successful!');
            return true;
        } else {
            const error = await response.text();
            alert('Registration failed: ' + error);
            return false;
        }
    } catch (error) {
        console.error('Registration error:', error);
        return false;
    }
}

// Login user
async function login(username, password) {
    try {
        const response = await fetch('http://localhost:8080/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, password })
        });
        
        if (response.ok) {
            const data = await response.json();
            authToken = data.token;
            localStorage.setItem('authToken', authToken);
            localStorage.setItem('username', data.username);
            alert('Login successful!');
            return true;
        } else {
            alert('Login failed: Invalid credentials');
            return false;
        }
    } catch (error) {
        console.error('Login error:', error);
        return false;
    }
}

// Logout user
function logout() {
    authToken = null;
    localStorage.removeItem('authToken');
    localStorage.removeItem('username');
    window.location.href = 'index.html';
}

// Check if user is logged in
function isLoggedIn() {
    const token = localStorage.getItem('authToken');
    if (token) {
        authToken = token;
        return true;
    }
    return false;
}
```

### 2. Product Functions

```javascript
// Load all products
async function loadProducts() {
    try {
        const response = await fetch('http://localhost:8080/api/products');
        const products = await response.json();
        displayProducts(products);
    } catch (error) {
        console.error('Error loading products:', error);
    }
}

// Load products by category
async function loadProductsByCategory(category) {
    try {
        const response = await fetch(`http://localhost:8080/api/products/category/${category}`);
        const products = await response.json();
        displayProducts(products);
    } catch (error) {
        console.error('Error loading products by category:', error);
    }
}

// Search products
async function searchProducts(searchTerm) {
    try {
        const response = await fetch(`http://localhost:8080/api/products/search?name=${searchTerm}`);
        const products = await response.json();
        displayProducts(products);
    } catch (error) {
        console.error('Error searching products:', error);
    }
}

// Display products in HTML
function displayProducts(products) {
    const container = document.getElementById('products-container');
    container.innerHTML = '';
    
    products.forEach(product => {
        const productDiv = document.createElement('div');
        productDiv.className = 'product-card';
        productDiv.innerHTML = `
            <img src="${product.imageUrl || '/images/default.jpg'}" alt="${product.name}">
            <h3>${product.name}</h3>
            <p class="category">${product.category}</p>
            <p class="description">${product.description}</p>
            <p class="price">$${product.price}</p>
            <button onclick="addToCart(${product.id})" class="add-to-cart-btn">Add to Cart</button>
        `;
        container.appendChild(productDiv);
    });
}
```

### 3. Cart Functions

```javascript
// Add item to cart
async function addToCart(productId, quantity = 1) {
    if (!isLoggedIn()) {
        alert('Please login to add items to cart');
        return;
    }
    
    try {
        const response = await fetch(`http://localhost:8080/api/cart/add?productId=${productId}&quantity=${quantity}`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (response.ok) {
            alert('Item added to cart!');
            loadCartItems(); // Refresh cart display
        } else {
            alert('Failed to add item to cart');
        }
    } catch (error) {
        console.error('Error adding to cart:', error);
    }
}

// Load cart items
async function loadCartItems() {
    if (!isLoggedIn()) {
        return;
    }
    
    try {
        const response = await fetch('http://localhost:8080/api/cart', {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (response.ok) {
            const cartItems = await response.json();
            displayCartItems(cartItems);
        }
    } catch (error) {
        console.error('Error loading cart:', error);
    }
}

// Display cart items
function displayCartItems(cartItems) {
    const container = document.getElementById('cart-container');
    container.innerHTML = '';
    
    let total = 0;
    
    cartItems.forEach(item => {
        const itemDiv = document.createElement('div');
        itemDiv.className = 'cart-item';
        const itemTotal = item.product.price * item.quantity;
        total += itemTotal;
        
        itemDiv.innerHTML = `
            <img src="${item.product.imageUrl || '/images/default.jpg'}" alt="${item.product.name}">
            <div class="item-details">
                <h4>${item.product.name}</h4>
                <p>$${item.product.price} x ${item.quantity} = $${itemTotal.toFixed(2)}</p>
                <div class="quantity-controls">
                    <button onclick="updateQuantity(${item.product.id}, ${item.quantity - 1})">-</button>
                    <span>${item.quantity}</span>
                    <button onclick="updateQuantity(${item.product.id}, ${item.quantity + 1})">+</button>
                </div>
                <button onclick="removeFromCart(${item.product.id})" class="remove-btn">Remove</button>
            </div>
        `;
        container.appendChild(itemDiv);
    });
    
    // Display total
    const totalDiv = document.createElement('div');
    totalDiv.className = 'cart-total';
    totalDiv.innerHTML = `<h3>Total: $${total.toFixed(2)}</h3>`;
    container.appendChild(totalDiv);
}

// Update quantity
async function updateQuantity(productId, newQuantity) {
    if (newQuantity <= 0) {
        removeFromCart(productId);
        return;
    }
    
    try {
        const response = await fetch(`http://localhost:8080/api/cart/update?productId=${productId}&quantity=${newQuantity}`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (response.ok) {
            loadCartItems();
        }
    } catch (error) {
        console.error('Error updating quantity:', error);
    }
}

// Remove from cart
async function removeFromCart(productId) {
    try {
        const response = await fetch(`http://localhost:8080/api/cart/remove?productId=${productId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (response.ok) {
            loadCartItems();
        }
    } catch (error) {
        console.error('Error removing from cart:', error);
    }
}

// Clear cart
async function clearCart() {
    if (!confirm('Are you sure you want to clear your cart?')) {
        return;
    }
    
    try {
        const response = await fetch('http://localhost:8080/api/cart/clear', {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (response.ok) {
            loadCartItems();
        }
    } catch (error) {
        console.error('Error clearing cart:', error);
    }
}
```

### 4. HTML Integration Example

```html
<!DOCTYPE html>
<html>
<head>
    <title>Product Page</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <header>
        <nav>
            <a href="index.html">Home</a>
            <a href="cart.html">Cart</a>
            <div id="auth-buttons">
                <button id="login-btn" onclick="showLoginForm()">Login</button>
                <button id="register-btn" onclick="showRegisterForm()">Register</button>
                <button id="logout-btn" onclick="logout()" style="display:none">Logout</button>
            </div>
        </nav>
    </header>

    <main>
        <div id="products-container">
            <!-- Products will be loaded here -->
        </div>
    </main>

    <!-- Login Form -->
    <div id="login-form" style="display:none">
        <h3>Login</h3>
        <input type="text" id="login-username" placeholder="Username">
        <input type="password" id="login-password" placeholder="Password">
        <button onclick="handleLogin()">Login</button>
        <button onclick="hideLoginForm()">Cancel</button>
    </div>

    <!-- Register Form -->
    <div id="register-form" style="display:none">
        <h3>Register</h3>
        <input type="text" id="register-username" placeholder="Username">
        <input type="email" id="register-email" placeholder="Email">
        <input type="password" id="register-password" placeholder="Password">
        <button onclick="handleRegister()">Register</button>
        <button onclick="hideRegisterForm()">Cancel</button>
    </div>

    <script>
        // Initialize page
        document.addEventListener('DOMContentLoaded', function() {
            if (isLoggedIn()) {
                document.getElementById('login-btn').style.display = 'none';
                document.getElementById('register-btn').style.display = 'none';
                document.getElementById('logout-btn').style.display = 'inline';
            }
            loadProducts();
        });

        // Form handlers
        async function handleLogin() {
            const username = document.getElementById('login-username').value;
            const password = document.getElementById('login-password').value;
            
            if (await login(username, password)) {
                hideLoginForm();
                location.reload();
            }
        }

        async function handleRegister() {
            const username = document.getElementById('register-username').value;
            const email = document.getElementById('register-email').value;
            const password = document.getElementById('register-password').value;
            
            if (await register(username, email, password)) {
                hideRegisterForm();
            }
        }

        function showLoginForm() {
            document.getElementById('login-form').style.display = 'block';
        }

        function hideLoginForm() {
            document.getElementById('login-form').style.display = 'none';
        }

        function showRegisterForm() {
            document.getElementById('register-form').style.display = 'block';
        }

        function hideRegisterForm() {
            document.getElementById('register-form').style.display = 'none';
        }
    </script>
</body>
</html>
```

## Testing the APIs

You can test the APIs using tools like Postman or curl:

### Test Registration
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"password123"}'
```

### Test Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

### Test Get Products
```bash
curl http://localhost:8080/api/products
```

## Security Notes

1. **JWT Secret**: Change the JWT secret in `application.properties` for production
2. **CORS**: Configure CORS origins for your frontend domain
3. **Password**: Use strong passwords in production
4. **HTTPS**: Use HTTPS in production environments

## Troubleshooting

1. **Database Connection Issues**: Check MySQL credentials and ensure the database exists
2. **CORS Errors**: Verify CORS configuration matches your frontend URL
3. **Authentication Issues**: Ensure JWT token is included in Authorization header
4. **Port Conflicts**: Change server.port in application.properties if 8080 is occupied

This backend provides a complete foundation for your e-commerce application with secure authentication, product management, and cart functionality.
