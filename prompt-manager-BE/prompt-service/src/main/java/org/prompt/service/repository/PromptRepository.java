package org.prompt.service.repository;

import org.prompt.service.model.Prompt;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

@Repository
public interface PromptRepository extends JpaRepository<Prompt, Long> {

    @Query("""
        SELECT p FROM Prompt p
        WHERE (:search IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.content) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:aiTool IS NULL OR p.aiTool = :aiTool)
          AND (:favorite IS NULL OR p.favorite = :favorite)
        """)
    Page<Prompt> findFilteredPrompts(
            @Param("search") String search,
            @Param("aiTool") String aiTool,
            @Param("favorite") Boolean favorite,
            Pageable pageable
    );

    Long countByFavoriteTrue();

    @Query("SELECT SUM(p.copies) FROM Prompt p")
    Long sumCopies();

    @Query("SELECT SUM(p.views) FROM Prompt p")
    Long sumViews();

    @Query("SELECT new map(p.aiTool as tool, COUNT(p) as count) FROM Prompt p GROUP BY p.aiTool")
    List<Map<String, Object>> countPromptsGroupedByAiTool();

    @Query("SELECT new map(p.title as title, COUNT(p) as count) FROM Prompt p WHERE p.favorite = true GROUP BY p.title ORDER BY COUNT(p) DESC")
    List<Map<String, Object>> topFavoritedPrompts(Pageable pageable);

    @Query("SELECT new map(p.title as title, p.views as count) FROM Prompt p ORDER BY p.views DESC")
    List<Map<String, Object>> topViewedPrompts(Pageable pageable);

    @Query("SELECT new map(p.title as title, p.copies as count) FROM Prompt p ORDER BY p.copies DESC")
    List<Map<String, Object>> topCopiedPrompts(Pageable pageable);

}
