package fr.ubo.mobilite.web.crud;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.entities.Course;
import fr.ubo.mobilite.repositories.CourseRepository;
import fr.ubo.mobilite.web.Api;

/**
 * CRUD généré de l'entité Course : {@code /webresources/course}.
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/course")
public class CourseController extends AbstractCrudController<Course> {

    /**
     * @param depot dépôt de l'entité
     */
    public CourseController(CourseRepository depot) {
        super(Course.class, depot);
    }
}
