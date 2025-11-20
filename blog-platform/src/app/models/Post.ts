import { Author } from "./Author";

export interface Post {
    id: number,
    title: string,
    content: string,
    author: Author,
    createdAt: string
}