import { useState } from 'react'

interface Props {
  title: string
  author?: string
  coverImageUrl?: string
}

function hueFromTitle(title: string): number {
  let hash = 0
  for (const ch of title) hash = (hash * 31 + ch.charCodeAt(0)) % 360
  return hash
}

/** Cover image with a generated coloured placeholder when the image is missing or fails to load. */
export default function BookCover({ title, author, coverImageUrl }: Props) {
  const [failedUrl, setFailedUrl] = useState<string | null>(null)
  const showImage = Boolean(coverImageUrl) && failedUrl !== coverImageUrl

  if (showImage) {
    return (
      <img
        className="book-cover"
        src={coverImageUrl}
        alt={`Cover of ${title}`}
        onError={() => setFailedUrl(coverImageUrl ?? null)}
      />
    )
  }
  const hue = hueFromTitle(title)
  return (
    <div
      className="book-cover book-cover-placeholder"
      style={{ background: `linear-gradient(160deg, hsl(${hue} 55% 38%), hsl(${hue} 60% 22%))` }}
      role="img"
      aria-label={`Cover of ${title}`}
    >
      <span className="cover-title">{title}</span>
      {author && <span className="cover-author">{author}</span>}
    </div>
  )
}
