import { getGenreById, getAllGenres, getGenreBySlug } from "../services/contentService";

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

        // this.genres = [];
        // for (const id of genreIds) {
        //   const response = await getGenreById(id);
        //   this.genres.push(response.payload.name);
        // }

        const promises = genreIds.map((id) => getGenreById(id));
        const responses = await Promise.all(promises);
        this.genres = responses.map((response) => response.payload.name);

        // console.log("Genres is: ", this.genres);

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

  },
};
