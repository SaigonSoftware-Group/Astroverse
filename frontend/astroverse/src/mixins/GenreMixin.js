import { getGenreById, getAllGenres, getGenreBySlug } from "../services/contentService";
import { createGenre } from "../services/contentService";

export default {
  data() {
    return {
      allGenres: [],
      genres: [],
      genre: {},
    };
  },
  methods: {
    async fetchGenreById(genreIds) {
      try {
        if (!genreIds) {
          console.log("No genre found");
        }
        // console.log("Genre IDs: ", genreIds);

        const promises = genreIds.map((id) => getGenreById(id));
        const responses = await Promise.all(promises);
        this.genres = responses.map((response) => response.payload.name);

        // console.log("Genres is: ", this.genres);
        // Store genreList in vuex
        

      } catch (error) {
        console.log("Get genre failed: ", error);
        return;
      }
    },

    async fetchAllGenres() {
      try {
        
        const response = await getAllGenres();
        this.allGenres = response.payload;
        console.log("All genres: ", this.allGenres);
        this.$store.dispatch("updateGenreList", this.genres);

      } catch (error) {
        console.log("Get all genres failed: ", error);
        return;

      }
    },

    async fetchGenreBySlug(slug) {
      try {

        const response = await getGenreBySlug(slug);
        this.genre = response.payload;
        console.log("Genre is: ", this.genre);

      } catch (error) {
        console.log("Get genre failed: ", error);
        return;
      }
    },


    async createNewGenre(genreData) {
      try {
        const response = await createGenre(genreData);
        console.log("Create genre successfully: ", response);
        return response; // Assuming the response contains the created genre data
        
      } catch (error) {
        console.error("Create genre failed: ", error);
        throw error;
      }
    }

  },
};
