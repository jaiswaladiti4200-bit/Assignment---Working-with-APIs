import requests._
import ujson._

@main
def main(): Unit = {

  val token = "BQApHUf8WlGhqRs0tEKzBadamThV4cfkyCxNlho-gORxB2V4hDGxt-72iNjDvX5SJD_BRijytyj3v-tVbGopegZ3NEXMDKDsj9kk-wvkttoHszIrA2ty3MHN5zWoyWqdSQ-AmqNyjtYxlK0YD3Fj1prE9TZR8dz2TLxmcCSX4hyePRY692kggJ4ZdrqNIL_8hoMnZyja85z3_RlRzOEFRLT_x_kdlRXvb0foYEuVtRrLRmeEuJVV3iFDfediPjKGzb5PuC4J_qfLt3GWWRZk5M5hikF9j2xWs8WzeMNK6oPC-n_vSXe64Ws3n4azU_LPvKfS4_upkUBL1e4n39pbBdHPFtzWyjmK1KNS7hGu2leHKcNEFla9FhZz-bvCXH7jPii5Cj9qeBOE2tOiHw-QMI3dhZL9"   // 🔴 put your token here
  val playlistId = "5Rrf7mqN8uus2AaQQQNdc1"

  val songs = getSongs(token, playlistId)

  // =====================
  // PART 1: TOP 10 SONGS
  // =====================
  val top10 = songs.sortBy(-_._2).take(10)

  println("Part 1)")
  top10.foreach { case (name, duration, _) =>
    println(s"$name , $duration")
  }
  // =====================
  // PART 2: ARTISTS
  // =====================
  val artistIds = top10.flatMap(_._3).distinct

  val headers = Map("Authorization" -> s"Bearer $token")

  val artistsData = artistIds.map { id =>
    Thread.sleep(100)
    val url = s"https://api.spotify.com/v1/artists/$id"

    val response = requests.get(url, headers = headers)
    val json = ujson.read(response.text())

    val name = json("name").str
    val followers = json("followers")("total").num.toLong

    (name, followers)
  }

  val sortedArtists = artistsData.sortBy(-_._2).take(10)

  println("\nPart 2)")
  sortedArtists.foreach { case (name, followers) =>
    println(s"$name : $followers")
  }
}

def getSongs(token: String, playlistId: String): List[(String, Long, List[String])] = {

  val url = s"https://api.spotify.com/v1/playlists/$playlistId"

  val response = requests.get(
    url,
    headers = Map("Authorization" -> s"Bearer $token")
  )

  val json = ujson.read(response.text())
  val items = json("tracks")("items").arr

  items.collect {
    case item if item.obj.contains("track") && item("track") != ujson.Null =>
      val track = item("track")

      val name = track("name").str
      val duration = track("duration_ms").num.toLong

      val artistIds = track("artists").arr.map(_("id").str).toList

      (name, duration, artistIds)
  }.toList
}