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
        'ff060ad4-316a-452d-8fcc-82a938690913_Bhuna-khichuri-recipe.jpg'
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
        '18ba8738-6058-4b31-8b23-1a4d6d8a9101_Tandoori-Chicken-Pizza-B-2.jpg'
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
        'f6d073e0-1b8c-4bb4-a8d4-f6e3c6bc1cd4_Chingri-Malaikari-FQ-3-5751.jpg'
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
        '11e45329-851f-4c46-a245-0ebccedef420_A_photo_of_popular_Bengali_dish_Sorshe_Ilish_served_traditionally.jpg'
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
        '989e1ebe-6ca9-43d6-899b-e352388a942c_pizza-sandwich-recipe.jpg'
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
