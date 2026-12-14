-- RecipeBook Demo Seed Data
-- Demo credentials for both users: password is "demo1234"
-- SHA-256("demo1234") = 0ead2060b65992dca4769af601a1b3a35ef38cfad2c2c465bb160ea764157c5d

USE recipe_book;

INSERT IGNORE INTO users (id, username, email, password_hash) VALUES
    (1, 'demo', 'demo@recipebook.local', '0ead2060b65992dca4769af601a1b3a35ef38cfad2c2c465bb160ea764157c5d'),
    (2, 'chef_amina', 'amina@recipebook.local', '0ead2060b65992dca4769af601a1b3a35ef38cfad2c2c465bb160ea764157c5d');

INSERT IGNORE INTO recipes (id, user_id, name, ingredients, description, category, budget, cooking_time, difficulty, image_file) VALUES
    (
        1,
        1,
        'Bhuna Khichuri',
        'Chinigura rice, roasted moong dal, onion, ginger-garlic paste, turmeric, bay leaf, cinnamon, cardamom, ghee, green chilies',
        'Aromatic Bengali spiced rice and lentil dish cooked until fluffy and served with fried eggplant or beef bhuna.',
        'Lunch',
        '250–500',
        45,
        'Medium',
        'bhuna-khichuri-recipe-2.jpg'
    ),
    (
        2,
        1,
        'Tandoori Chicken Pizza',
        'Pizza dough, marinated tandoori chicken, mozzarella cheese, red onion, bell pepper, tomato sauce, oregano',
        'Crispy homemade pizza topped with smoky tandoori chicken, melted mozzarella, and crunchy bell peppers.',
        'Dinner',
        '500+',
        40,
        'Medium',
        'tandoori-chicken-pizza-b-2.jpg'
    ),
    (
        3,
        2,
        'Chingri Malaikari',
        'Jumbo prawns, coconut milk, onion paste, ginger paste, turmeric, chili powder, garam masala, mustard oil, green chilies',
        'Classic Bengali prawn curry simmered in rich spiced coconut milk gravy with a hint of whole spices.',
        'Dinner',
        '500+',
        35,
        'Hard',
        'chingri-malaikari-fq-3-5751.jpg'
    ),
    (
        4,
        2,
        'Sorshe Ilish',
        'Hilsa fish steaks, yellow and black mustard seeds, green chilies, turmeric, nigella seeds, mustard oil, salt',
        'Traditional Hilsa fish cooked in a pungent, velvety mustard seed gravy with fragrant green chilies.',
        'Lunch',
        '500+',
        30,
        'Medium',
        'a-photo-of-popular-bengali-dish-sorshe-ilish-served-traditionally.jpg'
    ),
    (
        5,
        1,
        'Crispy Pizza Sandwich',
        'Sandwich bread, pizza sauce, shredded mozzarella, sweet corn, capsicum, onion, butter, chili flakes, oregano',
        'Quick and cheesy toasted sandwich packed with pizza flavors, ideal for a fast breakfast or evening snack.',
        'Breakfast',
        '100–250',
        15,
        'Easy',
        'pizza-sandwich-recipe.jpg'
    );

INSERT IGNORE INTO saved_recipes (user_id, recipe_id) VALUES
    (1, 3),
    (1, 4),
    (2, 1);

INSERT IGNORE INTO loved_recipes (user_id, recipe_id) VALUES
    (1, 1),
    (1, 3),
    (2, 1),
    (2, 2),
    (2, 5);
