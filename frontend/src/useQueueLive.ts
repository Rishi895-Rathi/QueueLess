import { useEffect } from 'react'
import { Client } from '@stomp/stompjs'

export function useQueueLive(queueId: string | undefined, onChange: () => void) {
  useEffect(() => {
    onChange()

    if (!queueId) {
      return
    }

    const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
    const client = new Client({
      brokerURL: `${protocol}://${window.location.host}/ws`,
      reconnectDelay: 3000,
    })

    client.onConnect = () => {
      onChange()
      client.subscribe(`/topic/queues/${queueId}`, () => onChange())
    }

    client.activate()

    return () => {
      void client.deactivate()
    }
  }, [queueId, onChange])
}