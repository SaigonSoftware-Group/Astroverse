import { getGenreById } from "../services/contentService";

export default {
  data() {
    return {
      genres: [],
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
  },
};
