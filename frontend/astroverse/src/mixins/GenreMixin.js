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
        if (
          !this.novel ||
          !this.novel.genreId ||
          this.novel.genreList.length === 0
        ) {
          console.log("No genre found");
        }

        const promises = genreIds.map((id) => getGenreById(id));
        const responses = await Promise.all(promises);

        this.genres = responses.map((response) => response.payload.name);
        
      } catch (error) {
        console.log("Get genre failed: ", error);
      }
    },
  },
};