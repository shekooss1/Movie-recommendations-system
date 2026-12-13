from pydantic import BaseModel, ConfigDict, Field


class ReviewRequest(BaseModel):
    model_config = ConfigDict(str_strip_whitespace=True)
    text: str = Field(min_length=1, max_length=2000)


class ReviewResponse(BaseModel):
    score: float | None = None   # probability fake, 0..1 (None if a rule decided)
    decision: str                # PUBLISH | PENDING | BLOCK
    reason: str | None = None


class RecommendRequest(BaseModel):
    history: list[int] = []            # modelIdx of liked movies, oldest -> newest
    exclude: list[int] = []            # already liked/rated: never recommend
    genderI: int = Field(0, ge=0, le=1)
    ageI: int = Field(0, ge=0, le=6)
    occI: int = Field(0, ge=0, le=20)
    n: int = Field(10, ge=1, le=50)


class RecommendResponse(BaseModel):
    items: list[int]      # modelIdx list
    source: str           # "model" | "popularity"
