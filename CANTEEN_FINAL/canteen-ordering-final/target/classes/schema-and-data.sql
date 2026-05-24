CREATE DATABASE IF NOT EXISTS canteen_db;
USE canteen_db;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  email VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS menu_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  description VARCHAR(500),
  price DOUBLE NOT NULL,
  image_url VARCHAR(1000)
);

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_name VARCHAR(200),
  user_id BIGINT,
  status VARCHAR(50) DEFAULT 'PLACED',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS order_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  menu_item_id BIGINT,
  order_id BIGINT,
  quantity INT,
  FOREIGN KEY (menu_item_id) REFERENCES menu_item(id),
  FOREIGN KEY (order_id) REFERENCES orders(id)
);

INSERT INTO menu_item (name, description, price, image_url) VALUES
('Veg Sandwich','Toasted veg sandwich with fresh veggies',49.0,'/images/food/veg-sandwich.svg'),
('Paneer Roll','Spicy paneer roll with chutney',80.0,'/images/food/paneer-roll.svg'),
('Samosa','Crispy potato samosa',15.0,'/images/food/samosa.svg'),
('Tea','Hot chai to warm your day',10.0,'/images/food/tea.svg'),
('Coffee','Strong hot coffee',20.0,'/images/food/coffee.svg'),
('Burger','Veg burger with sauce',99.0,'/images/food/burger.svg'),
('Pizza Slice','Cheesy veg pizza slice',120.0,'/images/food/pizza-slice.svg'),
('Cold Drink','Chilled soft drink',40.0,'/images/food/cold-drink.svg');
