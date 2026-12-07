CREATE UNIQUE INDEX uk_tag_user_color_ci
    ON public.tag (user_id, LOWER(color))
    WHERE color IS NOT NULL;