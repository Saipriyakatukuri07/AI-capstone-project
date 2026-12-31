-- Seed catalog data: categories, authors, publishers, books, coupons.

insert into categories (name, slug) values
    ('Fiction', 'fiction'), ('Non-fiction', 'non-fiction'),
    ('Romance', 'romance'), ('Mystery', 'mystery'), ('Science Fiction', 'science-fiction'),
    ('Fantasy', 'fantasy'), ('Historical', 'historical'), ('Biography', 'biography'),
    ('Self Help', 'self-help'), ('Memoir', 'memoir'), ('Travel', 'travel'), ('Cooking', 'cooking'),
    ('Children''s', 'childrens'), ('Young Adult', 'young-adult'),
    ('Comics & Graphic Novels', 'comics-graphic-novels'), ('Poetry', 'poetry'), ('Drama', 'drama'),
    ('Science', 'science'), ('Philosophy', 'philosophy'), ('Religion', 'religion'),
    ('Language Learning', 'language-learning');

insert into authors (name, bio) values
    ('Daniel Reed', 'Daniel Reed writes about simple living and clarity. His books have helped readers declutter their homes and minds.'),
    ('James Wright', 'James Wright is a coach and writer focused on practical goal setting and personal growth.'),
    ('Priya Nair', 'Priya Nair writes atmospheric mysteries and romances set in coastal India.'),
    ('Arjun Menon', 'Arjun Menon is a speculative fiction author known for science fiction and fantasy worlds.'),
    ('Kavita Sharma', 'Kavita Sharma is a historian and biographer of India''s forgotten figures.'),
    ('Meera Iyer', 'Meera Iyer is a travel writer and food columnist.'),
    ('Sara Thomas', 'Sara Thomas writes stories for children and young adults.'),
    ('Rohan Das', 'Rohan Das is a poet and graphic novelist.'),
    ('Ishaan Verma', 'Ishaan Verma writes plays and popular science.'),
    ('Leela Pillai', 'Leela Pillai explores philosophy and world religions for general readers.'),
    ('Anil Kapoor', 'Anil Kapoor is a language teacher and memoirist.');

insert into publishers (name) values ('Lantern House'), ('Orion Press'), ('Saffron Books');

insert into books (title, description, author_id, publisher_id, format, language, price, stock, delivery_days, copies_sold, published_on, cover_image_url)
select v.title, v.description, a.id, p.id, v.format, v.language, v.price, v.stock, v.delivery_days, v.copies_sold, current_date - v.age_days, v.cover
from (values
    ('Joy of Minimalism', 'Declutter your life to uncover peace, clarity, and joy.', 'Daniel Reed', 'Lantern House', 'PAPERBACK', 'English', 149.00, 120, 3, 5400, 20, '/covers/joy-of-minimalism.png'),
    ('The Path to Success', 'A practical guide to achieving goals with clarity and confidence.', 'James Wright', 'Orion Press', 'PAPERBACK', 'English', 359.00, 90, 3, 4800, 45, '/covers/the-path-to-success.png'),
    ('Midnight in Mumbai', 'A detective hunts a killer through monsoon-soaked streets.', 'Priya Nair', 'Saffron Books', 'PAPERBACK', 'English', 299.00, 60, 4, 2900, 120, '/covers/midnight-in-mumbai.png'),
    ('The Last Monsoon', 'Two strangers meet on the final train before the rains.', 'Priya Nair', 'Saffron Books', 'PAPERBACK', 'English', 249.00, 75, 4, 3100, 200, '/covers/the-last-monsoon.png'),
    ('Stars Beyond Orion', 'A crew of explorers crosses the galaxy to find a new home.', 'Arjun Menon', 'Orion Press', 'HARDCOVER', 'English', 399.00, 40, 5, 2100, 15, '/covers/stars-beyond-orion.png'),
    ('The Dragon''s Ledger', 'A banker discovers a dragon owes the kingdom a fortune.', 'Arjun Menon', 'Orion Press', 'PAPERBACK', 'English', 449.00, 55, 5, 1700, 60, '/covers/the-dragons-ledger.png'),
    ('Empire of Salt', 'The rise and fall of a coastal trading empire.', 'Kavita Sharma', 'Lantern House', 'PAPERBACK', 'English', 379.00, 35, 5, 1200, 300, '/covers/empire-of-salt.png'),
    ('A Life in Letters', 'A biography told through a lifetime of letters.', 'Kavita Sharma', 'Lantern House', 'HARDCOVER', 'English', 329.00, 25, 6, 900, 400, '/covers/a-life-in-letters.png'),
    ('Mindful Mornings', 'Small morning rituals that change your day.', 'Daniel Reed', 'Lantern House', 'PAPERBACK', 'English', 199.00, 150, 3, 4200, 90, '/covers/mindful-mornings.png'),
    ('Wander Lines', 'Essays from ten years on the road across India.', 'Meera Iyer', 'Saffron Books', 'PAPERBACK', 'English', 279.00, 45, 4, 1500, 250, '/covers/wander-lines.png'),
    ('The Spice Table', 'Family recipes and the stories behind them.', 'Meera Iyer', 'Saffron Books', 'HARDCOVER', 'English', 499.00, 30, 5, 2600, 30, '/covers/the-spice-table.png'),
    ('The Little Lantern', 'A small lantern lights the way home for a lost firefly.', 'Sara Thomas', 'Lantern House', 'PAPERBACK', 'English', 159.00, 200, 3, 3800, 10, '/covers/the-little-lantern.png'),
    ('Summer at Maple Lane', 'A summer of friendship and first love.', 'Sara Thomas', 'Orion Press', 'PAPERBACK', 'English', 219.00, 80, 4, 2400, 75, '/covers/summer-at-maple-lane.png'),
    ('Hero Hour', 'An ordinary clerk becomes the city''s reluctant hero.', 'Rohan Das', 'Orion Press', 'PAPERBACK', 'English', 349.00, 50, 4, 1900, 25, '/covers/hero-hour.png'),
    ('Quiet Verses', 'Poems about silence, rain and returning home.', 'Rohan Das', 'Saffron Books', 'PAPERBACK', 'English', 189.00, 65, 4, 800, 180, '/covers/quiet-verses.png'),
    ('The Curtain Falls', 'A theatre company stages its final play.', 'Ishaan Verma', 'Lantern House', 'PAPERBACK', 'English', 259.00, 40, 5, 600, 220, '/covers/the-curtain-falls.png'),
    ('Cosmos Simplified', 'The universe explained without the maths.', 'Ishaan Verma', 'Orion Press', 'PAPERBACK', 'English', 389.00, 70, 4, 3300, 50, '/covers/cosmos-simplified.png'),
    ('Questions of Being', 'A friendly tour of the big questions in philosophy.', 'Leela Pillai', 'Saffron Books', 'PAPERBACK', 'English', 319.00, 45, 5, 1100, 140, '/covers/questions-of-being.png'),
    ('Paths of Faith', 'How the world''s religions answer life''s questions.', 'Leela Pillai', 'Saffron Books', 'PAPERBACK', 'English', 269.00, 35, 5, 700, 330, '/covers/paths-of-faith.png'),
    ('Learn Hindi in 30 Days', 'A daily plan to speak everyday Hindi.', 'Anil Kapoor', 'Lantern House', 'PAPERBACK', 'English', 229.00, 100, 3, 3500, 5, '/covers/learn-hindi-in-30-days.png'),
    ('My Father''s House', 'A memoir of growing up in a small town.', 'Anil Kapoor', 'Lantern House', 'PAPERBACK', 'English', 239.00, 30, 5, 1000, 280, '/covers/my-fathers-house.png'),
    ('Madhushala Reimagined', 'Classic verses retold for a new generation.', 'Rohan Das', 'Saffron Books', 'EBOOK', 'Hindi', 99.00, 999, 0, 1400, 35, '/covers/madhushala-reimagined.png'),
    ('Seekh Hindi Aasani Se', 'Learn Hindi step by step with simple lessons.', 'Anil Kapoor', 'Lantern House', 'PAPERBACK', 'Hindi', 189.00, 80, 3, 900, 65, '/covers/seekh-hindi-aasani-se.png')
) as v(title, description, author, publisher, format, language, price, stock, delivery_days, copies_sold, age_days, cover)
join authors a on a.name = v.author
join publishers p on p.name = v.publisher;

insert into book_categories (book_id, category_id)
select b.id, c.id
from (values
    ('Joy of Minimalism', 'Non-fiction'), ('Joy of Minimalism', 'Self Help'),
    ('The Path to Success', 'Non-fiction'), ('The Path to Success', 'Self Help'),
    ('Midnight in Mumbai', 'Fiction'), ('Midnight in Mumbai', 'Mystery'),
    ('The Last Monsoon', 'Fiction'), ('The Last Monsoon', 'Romance'),
    ('Stars Beyond Orion', 'Fiction'), ('Stars Beyond Orion', 'Science Fiction'),
    ('The Dragon''s Ledger', 'Fiction'), ('The Dragon''s Ledger', 'Fantasy'),
    ('Empire of Salt', 'Fiction'), ('Empire of Salt', 'Historical'),
    ('A Life in Letters', 'Non-fiction'), ('A Life in Letters', 'Biography'),
    ('Mindful Mornings', 'Non-fiction'), ('Mindful Mornings', 'Self Help'),
    ('Wander Lines', 'Non-fiction'), ('Wander Lines', 'Travel'),
    ('The Spice Table', 'Non-fiction'), ('The Spice Table', 'Cooking'),
    ('The Little Lantern', 'Fiction'), ('The Little Lantern', 'Children''s'),
    ('Summer at Maple Lane', 'Fiction'), ('Summer at Maple Lane', 'Young Adult'), ('Summer at Maple Lane', 'Romance'),
    ('Hero Hour', 'Fiction'), ('Hero Hour', 'Comics & Graphic Novels'),
    ('Quiet Verses', 'Fiction'), ('Quiet Verses', 'Poetry'),
    ('The Curtain Falls', 'Fiction'), ('The Curtain Falls', 'Drama'),
    ('Cosmos Simplified', 'Non-fiction'), ('Cosmos Simplified', 'Science'),
    ('Questions of Being', 'Non-fiction'), ('Questions of Being', 'Philosophy'),
    ('Paths of Faith', 'Non-fiction'), ('Paths of Faith', 'Religion'),
    ('Learn Hindi in 30 Days', 'Non-fiction'), ('Learn Hindi in 30 Days', 'Language Learning'),
    ('My Father''s House', 'Non-fiction'), ('My Father''s House', 'Memoir'),
    ('Madhushala Reimagined', 'Fiction'), ('Madhushala Reimagined', 'Poetry'),
    ('Seekh Hindi Aasani Se', 'Non-fiction'), ('Seekh Hindi Aasani Se', 'Language Learning')
) as v(title, category)
join books b on b.title = v.title
join categories c on c.name = v.category;

insert into coupons (code, discount_type, discount_value, min_order_amount, active, expires_on) values
    ('SAVE100', 'FLAT', 100.00, 300.00, true, null),
    ('BOOK10', 'PERCENT', 10.00, 0.00, true, null);
