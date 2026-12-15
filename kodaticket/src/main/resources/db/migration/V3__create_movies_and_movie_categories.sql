create table movies(
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    duration_minutes INT NOT NULL,
    release_date DATE NOT NULL,
    rating VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chck_duration_minutes
        CHECK (duration_minutes >0)
);

create table movies_categories(
    movie_id Bigint NOT NULL,
    category_id bigint NOT NULL,
    PRIMARY KEY (movie_id, category_id),
    CONSTRAINT fk_movie_categories_movie
        FOREIGN KEY(movie_id) REFERENCES movies (id) on delete CASCADE,
    CONSTRAINT fk_movie_categories_category
        FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE RESTRICT
);

CREATE INDEX idx_movie_categories_category_id ON movies_categories(category_id);