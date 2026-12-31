import { useEffect, useState } from 'react'

export default function QrCard({ queueId }: { queueId: string }) {
  const [url, setUrl] = useState('')

  useEffect(() => {
    let objectUrl = ''

    fetch(`/api/queues/${queueId}/qr`, {
      headers: { Authorization: `Bearer ${sessionStorage.getItem('jwt')}` },
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error('QR load failed')
        }

        return response.blob()
      })
      .then((blob) => {
        objectUrl = URL.createObjectURL(blob)
        setUrl(objectUrl)
      })
      .catch(() => setUrl(''))

    return () => {
      URL.revokeObjectURL(objectUrl)
    }
  }, [queueId])

  if (!url) {
    return null
  }

  return (
    <div className="card text-center">
      <img className="mx-auto w-48" src={url} alt="Queue QR code" />
      <a className="btn-light inline-block" href={url} download="queue-qr.png">Download QR</a>
    </div>
  )
}