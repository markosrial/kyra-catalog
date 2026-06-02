package com.kyra.catalogsrv.infrastructure.clients.hardcover;

public class HardcoverAPIClientMixin {

  public static final String SAMPLE_SEARCH = """
        {
           "data": {
               "search": {
                   "results": {
                       "facet_counts": [],
                       "found": 199,
                       "hits": [
                           {
                               "document": {
                                   "activities_count": 0,
                                   "alternative_titles": [
                                       "Harry Potter and the Philosopher's Stone"
                                   ],
                                   "author_names": [
                                       "J.K. Rowling"
                                   ],
                                   "book_category_id": 1,
                                   "compilation": false,
                                   "content_warnings": [],
                                   "contribution_types": [
                                       "Author"
                                   ],
                                   "contributions": [
                                       {
                                           "author": {
                                               "id": 10001,
                                               "image": {
                                                   "color": "#eed8ce",
                                                   "color_name": "Silver",
                                                   "height": 461,
                                                   "id": 31962,
                                                   "url": "https://assets.hardcover.app/authors/10001/9990001-L.jpg",
                                                   "width": 468
                                               },
                                               "name": "J.K. Rowling",
                                               "slug": "jk-rowling"
                                           }
                                       }
                                   ],
                                   "featured_series": {
                                       "details": "4",
                                       "featured": true,
                                       "id": 999888,
                                       "position": 1,
                                       "series": {
                                           "books_count": 21,
                                           "id": 1185,
                                           "name": "Harry Potter",
                                           "primary_books_count": 7,
                                           "slug": "harry-potter"
                                       },
                                       "unreleased": false
                                   },
                                   "featured_series_position": 1,
                                   "description": "Harry proves his worth while attending Hogwarts School for Witchcraft and Wizardry.",
                                   "genres": [
                                      "Fantasy",
                                      "Adventures"
                                   ],
                                   "has_audiobook": false,
                                   "has_ebook": true,
                                   "id": "1234567",
                                   "image": {
                                       "color": "#0052ad",
                                       "color_name": "Blue",
                                       "height": 80,
                                       "id": 938695,
                                       "url": "https://assets.hardcover.app/external_data/12345678/sample-hp.jpeg",
                                       "width": 50
                                   },
                                   "isbns": [
                                      "9123513683",
                                      "9789123513680"
                                   ],
                                   "lists_count": 0,
                                   "moods": [],
                                   "pages": 640,
                                   "prompts_count": 0,
                                   "rating": 5,
                                   "ratings_count": 1,
                                   "release_date": "2000-01-01",
                                   "release_year": 2000,
                                   "reviews_count": 0,
                                   "series_ids": [
                                       1185
                                   ],
                                   "series_names": [
                                       "Harry Potter"
                                   ],
                                   "slug": "harry-potter-and-the-philosophers-stone",
                                   "tags": [],
                                   "title": "Harry Potter and the Philosopher's Stone",
                                   "users_count": 1,
                                   "users_read_count": 1
                               },
                               "highlight": {
                                   "title": {
                                       "matched_tokens": [
                                           "Harry",
                                           "potter"
                                       ],
                                       "snippet": "<mark>Harry</mark> <mark>Potter</mark> and the Philosopher's Stone"
                                   }
                               },
                               "highlights": [
                                   {
                                       "field": "title",
                                       "matched_tokens": [
                                           "Harry",
                                           "Potter"
                                       ],
                                       "snippet": "<mark>Harry</mark> <mark>Potter</mark> and the Philosopher's Stone"
                                   }
                               ],
                               "text_match": 1157451471441100800,
                               "text_match_info": {
                                   "best_field_score": "2211897868288",
                                   "best_field_weight": 5,
                                   "fields_matched": 1,
                                   "num_tokens_dropped": 0,
                                   "score": "1157451471441100841",
                                   "tokens_matched": 2,
                                   "typo_prefix_score": 0
                               }
                           }
                       ],
                       "out_of": 2345678,
                       "page": 1,
                       "request_params": {
                           "collection_name": "Book_production_1760914612",
                           "first_q": "Harry Potter",
                           "per_page": 1,
                           "q": "Harry Potter"
                       },
                       "search_cutoff": false,
                       "search_time_ms": 2
                   }
               }
           }
       }
      """;

  public static final String EMPTY_SEARCH = """
        {
             "data": {
                 "search": {
                     "results": {
                         "facet_counts": [],
                         "found": 0,
                         "hits": [],
                         "out_of": 0,
                         "page": 1,
                         "request_params": {
                             "first_q": "Harry Potter",
                             "per_page": 1,
                             "q": "Harry Potter"
                         },
                         "search_cutoff": false,
                         "search_time_ms": 3
                     }
                 }
             }
         }
      """;

}
